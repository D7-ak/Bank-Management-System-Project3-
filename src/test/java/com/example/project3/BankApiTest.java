package com.example.project3;

import com.example.project3.Model.Account;
import com.example.project3.Model.User;
import com.example.project3.Repository.AccountRepo;
import com.example.project3.Repository.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Runs requests through the real security rules, controllers, services and an in-memory database. */
@SpringBootTest
@AutoConfigureMockMvc
class BankApiTest {

    private static final String PASSWORD = "password-123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AccountRepo accountRepo;

    private Integer saraId;
    private Integer omarId;

    @BeforeEach
    void createCustomersAndEmployee() throws Exception {
        accountRepo.deleteAll();
        userRepo.findAll().stream().filter(user -> !user.getRole().equals("ADMIN")).forEach(userRepo::delete);

        send(null, post("/api/v1/customer/add-customer"), customerJson("sara")).andExpect(status().isCreated());
        send(null, post("/api/v1/customer/add-customer"), customerJson("omar")).andExpect(status().isCreated());
        send("admin", post("/api/v1/employee/add-employee"), employeeJson("teller")).andExpect(status().isCreated());
        saraId = userRepo.findUserByUsername("sara").getId();
        omarId = userRepo.findUserByUsername("omar").getId();
    }

    // ---- money

    @Test
    void depositWithdrawAndTransferMoveTheExactAmount() throws Exception {
        Integer sara = accountWith("sara", "0.30");
        Integer omar = accountWith("omar", "5.00");

        send("sara", put("/api/v1/account/withdraw/" + sara), amount("0.10")).andExpect(status().isOk());
        send("sara", put("/api/v1/account/transfer"), transfer(sara, omar, "0.20")).andExpect(status().isOk());

        assertBalance(sara, "0.00");
        assertBalance(omar, "5.20");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-50", "0", "0.001"})
    void rejectsAmountsThatAreNotPositiveMoney(String amount) throws Exception {
        Integer sara = accountWith("sara", "100.00");
        Integer omar = accountWith("omar", "100.00");

        send("sara", put("/api/v1/account/transfer"), transfer(sara, omar, amount)).andExpect(status().isBadRequest());
        send("sara", put("/api/v1/account/withdraw/" + sara), amount(amount)).andExpect(status().isBadRequest());
        send("sara", put("/api/v1/account/deposit/" + sara), amount(amount)).andExpect(status().isBadRequest());

        assertBalance(sara, "100.00");
        assertBalance(omar, "100.00");
    }

    @Test
    void rejectsSpendingMoreThanTheBalance() throws Exception {
        Integer sara = accountWith("sara", "10.00");
        Integer omar = accountWith("omar", "0.00");

        send("sara", put("/api/v1/account/withdraw/" + sara), amount("10.01")).andExpect(status().isBadRequest());
        send("sara", put("/api/v1/account/transfer"), transfer(sara, omar, "10.01")).andExpect(status().isBadRequest());

        assertBalance(sara, "10.00");
        assertBalance(omar, "0.00");
    }

    @Test
    void rejectsTransferToTheSameAccount() throws Exception {
        Integer sara = accountWith("sara", "10.00");

        send("sara", put("/api/v1/account/transfer"), transfer(sara, sara, "5")).andExpect(status().isBadRequest());

        assertBalance(sara, "10.00");
    }

    @Test
    void newAccountStartsEmptyAndInactiveWhateverTheClientSends() throws Exception {
        send("sara", post("/api/v1/account/add"), "{\"balance\": 1000000, \"isActive\": true}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void accountWithMoneyCannotBeDeleted() throws Exception {
        Integer full = accountWith("sara", "1.00");
        Integer empty = accountWith("sara", "0.00");

        send("sara", delete("/api/v1/account/delete/" + full), null).andExpect(status().isBadRequest());
        send("sara", delete("/api/v1/customer/delete/" + saraId), null).andExpect(status().isBadRequest());
        send("sara", delete("/api/v1/account/delete/" + empty), null).andExpect(status().isOk());

        assertThat(accountRepo.existsById(full)).isTrue();
        assertThat(accountRepo.existsById(empty)).isFalse();
    }

    // ---- ownership

    @Test
    void customerCannotTouchAnotherCustomersAccount() throws Exception {
        Integer sara = accountWith("sara", "0.00");
        Integer omar = accountWith("omar", "100.00");

        send("sara", put("/api/v1/account/withdraw/" + omar), amount("1")).andExpect(status().isNotFound());
        send("sara", put("/api/v1/account/transfer"), transfer(omar, sara, "1")).andExpect(status().isNotFound());
        send("sara", delete("/api/v1/account/delete/" + omar), null).andExpect(status().isNotFound());
        send("sara", get("/api/v1/account/get"), null).andExpect(jsonPath("$", hasSize(1)));

        assertBalance(omar, "100.00");
    }

    @Test
    void customerCanChangeOnlyTheirOwnProfile() throws Exception {
        send("sara", put("/api/v1/customer/update/" + omarId), customerJson("hacked")).andExpect(status().isForbidden());
        send("sara", delete("/api/v1/customer/delete/" + omarId), null).andExpect(status().isForbidden());
        assertThat(userRepo.findUserByUsername("omar")).isNotNull();

        send("sara", put("/api/v1/customer/update/" + saraId), customerJson("sara2")).andExpect(status().isOk());
        send("sara2", delete("/api/v1/customer/delete/" + saraId), null).andExpect(status().isOk());
        assertThat(userRepo.existsById(saraId)).isFalse();
    }

    // ---- roles

    @Test
    void blockedCustomerCannotUnblockThemselves() throws Exception {
        Integer sara = accountWith("sara", "50.00");

        send("teller", put("/api/v1/account/block-account/" + sara), null).andExpect(status().isOk());
        send("sara", put("/api/v1/account/active-account/" + sara), null).andExpect(status().isForbidden());
        send("sara", put("/api/v1/account/withdraw/" + sara), amount("1")).andExpect(status().isBadRequest());

        send("admin", put("/api/v1/account/active-account/" + sara), null).andExpect(status().isOk());
        send("sara", put("/api/v1/account/withdraw/" + sara), amount("1")).andExpect(status().isOk());
    }

    @Test
    void onlyAdminManagesEmployees() throws Exception {
        Integer tellerId = userRepo.findUserByUsername("teller").getId();

        send(null, post("/api/v1/employee/add-employee"), employeeJson("intruder")).andExpect(status().isUnauthorized());
        send("sara", post("/api/v1/employee/add-employee"), employeeJson("intruder")).andExpect(status().isForbidden());
        send("teller", put("/api/v1/employee/update/" + tellerId), employeeJson("teller")).andExpect(status().isForbidden());
        send("admin", put("/api/v1/employee/update/" + tellerId), employeeJson("teller")).andExpect(status().isOk());
        send("admin", delete("/api/v1/employee/delete/" + tellerId), null).andExpect(status().isOk());

        assertThat(userRepo.findUserByUsername("intruder")).isNull();
        assertThat(userRepo.existsById(tellerId)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"account", "customer", "employee"})
    void onlyAdminSeesFullListsAndTheyContainNoPasswords(String resource) throws Exception {
        accountWith("sara", "1.00");
        String url = "/api/v1/" + resource + "/get-all";

        send("sara", get(url), null).andExpect(status().isForbidden());
        send("teller", get(url), null).andExpect(status().isForbidden());
        send("admin", get(url), null).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void wrongPasswordAndUnknownUserAreBothRejected() throws Exception {
        mvc.perform(get("/api/v1/customer/get").with(httpBasic("sara", "wrong"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/customer/get").with(httpBasic("nobody", "wrong"))).andExpect(status().isUnauthorized());
    }

    // ---- errors and docs

    @Test
    void duplicateUsernameGivesAClearErrorWithoutDatabaseDetails() throws Exception {
        send(null, post("/api/v1/customer/add-customer"), customerJson("sara"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username or email is already taken"));
    }

    @Test
    void apiDocsArePublic() throws Exception {
        send(null, get("/v3/api-docs"), null).andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/v1/account/transfer")));
    }

    // ---- helpers

    private ResultActions send(String username, MockHttpServletRequestBuilder request, String json) throws Exception {
        if (username != null) {
            request.with(httpBasic(username, username.equals("admin") ? "admin-test-password" : PASSWORD));
        }
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(request);
    }

    /** Opens an account through the API, has the teller activate it, and deposits the starting balance. */
    private Integer accountWith(String username, String balance) throws Exception {
        send(username, post("/api/v1/account/add"), null).andExpect(status().isCreated());
        User user = userRepo.findUserByUsername(username);
        Integer id = accountRepo.findAccountsByCustomer_Id(user.getId()).stream()
                .mapToInt(Account::getId).max().orElseThrow();
        send("teller", put("/api/v1/account/active-account/" + id), null).andExpect(status().isOk());
        if (new BigDecimal(balance).signum() > 0) {
            send(username, put("/api/v1/account/deposit/" + id), amount(balance)).andExpect(status().isOk());
        }
        return id;
    }

    private void assertBalance(Integer accountId, String expected) {
        assertThat(accountRepo.findById(accountId).orElseThrow().getBalance()).isEqualByComparingTo(expected);
    }

    private static String amount(String amount) {
        return "{\"amount\": %s}".formatted(amount);
    }

    private static String transfer(Integer from, Integer to, String amount) {
        return "{\"fromAccountId\": %d, \"toAccountId\": %d, \"amount\": %s}".formatted(from, to, amount);
    }

    private static String customerJson(String username) {
        return """
                {"username": "%s", "password": "%s", "name": "Test User", "email": "%s@example.com",
                 "phoneNumber": "0500000000"}""".formatted(username, PASSWORD, username);
    }

    private static String employeeJson(String username) {
        return """
                {"username": "%s", "password": "%s", "name": "Test User", "email": "%s@example.com",
                 "position": "Teller", "salary": 9000}""".formatted(username, PASSWORD, username);
    }
}

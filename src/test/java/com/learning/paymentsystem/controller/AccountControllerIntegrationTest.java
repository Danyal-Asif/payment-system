package com.learning.paymentsystem.controller;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;
import com.learning.paymentsystem.repository.AccountRepository;
import com.learning.paymentsystem.repository.TransactionRepository;

import jakarta.transaction.Transactional;

@SpringBootTest(properties = { "app.outbox.publisher.enabled=false" })
@AutoConfigureMockMvc
@Transactional
public class AccountControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private TransactionRepository transactionRepo;

	@Test
	void shouldCreateAccountSuccessfully() throws Exception {
		String requestBody = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}
				""";

		MvcResult result = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBody))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();

		Long accountId = accountRepository.findAll().stream()
				.filter(account -> account.getAccountHolderName().equals("Haris")).findFirst().orElseThrow().getId();
		assertThat(accountId).isNotNull();
		assertThat(accountRepository.findById(accountId)).isPresent();
	}

	@Test
	void shouldRejectAccountCreationWithBlankName() throws Exception {
		String requestBody = """
				{
				"accountHolderName":"",
				"initialBalance":5000.00
				}
				""";
		Long initialCount = accountRepository.count();

		mockMvc.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBody))
				.andExpect(status().isBadRequest());
		assertThat(accountRepository.count()).isEqualTo(initialCount);

	}

	@Test
	void shouldRejectAccountCreationWithNullBalance() throws Exception {

		String requestBody = """
				{
				    "accountHolderName": "Haris",
				    "initialBalance": null
				}
				""";

		long initialAccountCount = accountRepository.count();

		mockMvc.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("initialBalance: Initial Balance is required"));

		assertThat(accountRepository.count()).isEqualTo(initialAccountCount);
	}

	@Test
	void shouldRejectAccountCreationWithNegativeBalance() throws Exception {

		String requestBody = """
				{
				    "accountHolderName": "Haris",
				    "initialBalance": -500.00
				}
				""";

		long initialAccountCount = accountRepository.count();

		mockMvc.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("initialBalance: Initial Balance cannot be negative"));

		assertThat(accountRepository.count()).isEqualTo(initialAccountCount);
	}

	@Test
	void shouldFetchAnExistingAccountSuccessfully() throws Exception {

		long initialAccountCount = accountRepository.count();

		mockMvc.perform(get("/api/account/10")).andExpect(status().isOk()).andExpect(jsonPath("$.Id").value(10))
				.andExpect(jsonPath("$.accountHolderName").value("Amjad"))
				.andExpect(jsonPath("$.balance").value(9000.00));

		assertThat(accountRepository.count()).isEqualTo(initialAccountCount);
	}

	@Test
	void shouldNotFetchANonExistingAccount() throws Exception {

		long initialAccountCount = accountRepository.count();

		mockMvc.perform(get("/api/account/101")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Account not found with ID: 101"));

		assertThat(accountRepository.count()).isEqualTo(initialAccountCount);
	}

	@Test
	void shouldBeReturnSuccessfullTransfer() throws Exception {

		String requestBodyOfAccount1 = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}""";

		String requestBodyOfAccount2 = """
				{
				"accountHolderName":"Ahmed",
				"initialBalance":5000.00
				}""";

		long initialAccountCount = accountRepository.count();
		long initialTransactionRepo = transactionRepo.count();
		MvcResult resultAccount1 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount1))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();
		String account1Response = resultAccount1.getResponse().getContentAsString();
		int tempSenderId = JsonPath.read(account1Response, "$.Id");
		long senderId = tempSenderId;
		MvcResult resultAccount2 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount2))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Ahmed")).andReturn();
		assertThat(accountRepository.count()).isEqualTo(initialAccountCount + 2);
		String account2Response = resultAccount2.getResponse().getContentAsString();
		int tempReceiverId = JsonPath.read(account2Response, "$.Id");
		long receiverId = tempReceiverId;
		BigDecimal transferAmount = new BigDecimal(2000);
		String requestBodyOfTransfer = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount + """
				}""";

		MvcResult transferResult = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", "IdempotencyKey-009").content(requestBodyOfTransfer))
				.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUCCESS"))
				.andExpect(jsonPath("$.sender.accountHolderName").value("Haris"))
				.andExpect(jsonPath("$.receiver.accountHolderName").value("Ahmed")).andReturn();
		assertThat(transactionRepo.count()).isEqualTo(initialTransactionRepo + 1);

		String senderGetURL = "/api/account/" + senderId;

		mockMvc.perform(get(senderGetURL)).andExpect(status().isOk()).andExpect(jsonPath("$.Id").value(senderId))
				.andExpect(jsonPath("$.accountHolderName").value("Haris"))
				.andExpect(jsonPath("$.balance").value(3000.00));
		String receiverGetURL = "/api/account/" + receiverId;
		mockMvc.perform(get(receiverGetURL)).andExpect(status().isOk()).andExpect(jsonPath("$.Id").value(receiverId))
				.andExpect(jsonPath("$.accountHolderName").value("Ahmed"))
				.andExpect(jsonPath("$.balance").value(7000.00));

	}

	@Test
	void shouldRejectInsufficentBalanceTransfer() throws Exception {

		String requestBodyOfAccount1 = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}""";

		String requestBodyOfAccount2 = """
				{
				"accountHolderName":"Ahmed",
				"initialBalance":5000.00
				}""";

		long initialAccountCount = accountRepository.count();
		long initialTransactionRepo = transactionRepo.count();
		MvcResult resultAccount1 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount1))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();
		String account1Response = resultAccount1.getResponse().getContentAsString();
		int tempSenderId = JsonPath.read(account1Response, "$.Id");
		long senderId = tempSenderId;
		MvcResult resultAccount2 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount2))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Ahmed")).andReturn();
		assertThat(accountRepository.count()).isEqualTo(initialAccountCount + 2);
		String account2Response = resultAccount2.getResponse().getContentAsString();
		int tempReceiverId = JsonPath.read(account2Response, "$.Id");
		long receiverId = tempReceiverId;
		BigDecimal transferAmount = new BigDecimal(7000);
		String requestBodyOfTransfer = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount + """
				}""";

		MvcResult transferResult = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", "IdempotencyKey-009").content(requestBodyOfTransfer))
				.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.status").value("422"))
				.andExpect(jsonPath("$.message").value("Insufficent balance")).andReturn();
		assertThat(transactionRepo.count()).isEqualTo(initialTransactionRepo);

		String senderGetURL = "/api/account/" + senderId;

		mockMvc.perform(get(senderGetURL)).andExpect(status().isOk()).andExpect(jsonPath("$.Id").value(senderId))
				.andExpect(jsonPath("$.accountHolderName").value("Haris"))
				.andExpect(jsonPath("$.balance").value(5000.00));
		String receiverGetURL = "/api/account/" + receiverId;
		mockMvc.perform(get(receiverGetURL)).andExpect(status().isOk()).andExpect(jsonPath("$.Id").value(receiverId))
				.andExpect(jsonPath("$.accountHolderName").value("Ahmed"))
				.andExpect(jsonPath("$.balance").value(5000.00));
	}

	@Test
	void shouldRejectSameAccountBalanceTransfer() throws Exception {

		String requestBodyOfAccount1 = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}""";

		String requestBodyOfAccount2 = """
				{
				"accountHolderName":"Ahmed",
				"initialBalance":5000.00
				}""";

		long initialAccountCount = accountRepository.count();
		long initialTransactionRepo = transactionRepo.count();
		MvcResult resultAccount1 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount1))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();
		String account1Response = resultAccount1.getResponse().getContentAsString();
		int tempSenderId = JsonPath.read(account1Response, "$.Id");
		long senderId = tempSenderId;
		MvcResult resultAccount2 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount2))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Ahmed")).andReturn();
		assertThat(accountRepository.count()).isEqualTo(initialAccountCount + 2);
		String account2Response = resultAccount2.getResponse().getContentAsString();
		int tempReceiverId = JsonPath.read(account2Response, "$.Id");
		long receiverId = senderId;
		BigDecimal transferAmount = new BigDecimal(7000);
		String requestBodyOfTransfer = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount + """
				}""";

		MvcResult transferResult = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", "IdempotencyKey-009").content(requestBodyOfTransfer))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value("400"))
				.andExpect(jsonPath("$.message").value("Sender and Receiver cannot be the same account")).andReturn();
		assertThat(transactionRepo.count()).isEqualTo(initialTransactionRepo);

	}

	@Test
	void sameTransfersOnSameIdempotencyKeyShouldOccurOnlyOnce() throws Exception {

		String requestBodyOfAccount1 = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}""";

		String requestBodyOfAccount2 = """
				{
				"accountHolderName":"Ahmed",
				"initialBalance":5000.00
				}""";

		long initialAccountCount = accountRepository.count();
		long initialTransactionRepo = transactionRepo.count();
		MvcResult resultAccount1 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount1))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();
		String account1Response = resultAccount1.getResponse().getContentAsString();
		int tempSenderId = JsonPath.read(account1Response, "$.Id");
		long senderId = tempSenderId;
		MvcResult resultAccount2 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount2))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Ahmed")).andReturn();
		assertThat(accountRepository.count()).isEqualTo(initialAccountCount + 2);
		String account2Response = resultAccount2.getResponse().getContentAsString();
		int tempReceiverId = JsonPath.read(account2Response, "$.Id");
		long receiverId = tempReceiverId;
		BigDecimal transferAmount = new BigDecimal(2000);
		String requestBodyOfTransfer = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount + """
				}""";
		String idempotencyKey = "IdempotencyKey-009";
		MvcResult transferResult1 = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", idempotencyKey).content(requestBodyOfTransfer))
				.andExpect(status().isOk()).andReturn();

		MvcResult transferResult2 = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", idempotencyKey).content(requestBodyOfTransfer))
				.andExpect(status().isOk()).andReturn();

		assertThat(transactionRepo.count()).isEqualTo(initialTransactionRepo + 1);

		String transfer1 = transferResult1.getResponse().getContentAsString();
		String transfer2 = transferResult2.getResponse().getContentAsString();

		JSONAssert.assertEquals(transfer1, transfer2, JSONCompareMode.STRICT);
	}

	@Test
	void useOfExistingIdempotencyKeyShouldConflictTransfer() throws Exception {

		String requestBodyOfAccount1 = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}""";

		String requestBodyOfAccount2 = """
				{
				"accountHolderName":"Ahmed",
				"initialBalance":5000.00
				}""";

		long initialAccountCount = accountRepository.count();
		long initialTransactionRepo = transactionRepo.count();
		MvcResult resultAccount1 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount1))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();
		String account1Response = resultAccount1.getResponse().getContentAsString();
		int tempSenderId = JsonPath.read(account1Response, "$.Id");
		long senderId = tempSenderId;
		MvcResult resultAccount2 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount2))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Ahmed")).andReturn();
		assertThat(accountRepository.count()).isEqualTo(initialAccountCount + 2);
		String account2Response = resultAccount2.getResponse().getContentAsString();
		int tempReceiverId = JsonPath.read(account2Response, "$.Id");
		long receiverId = tempReceiverId;
		BigDecimal transferAmount = new BigDecimal(2000);
		String requestBodyOfTransfer1 = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount + """
				}""";
		BigDecimal transferAmount2 = new BigDecimal(4000);
		String requestBodyOfTransfer2 = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount2 + """
				}""";
		String idempotencyKey = "IdempotencyKey-009";
		MvcResult transferResult1 = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", idempotencyKey).content(requestBodyOfTransfer1))
				.andExpect(status().isOk()).andReturn();

		MvcResult transferResult2 = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", idempotencyKey).content(requestBodyOfTransfer2))
				.andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("Conflict"))
				.andExpect(jsonPath("$.message").value("Idempotency key was already used for a different request"))
				.andReturn();

		assertThat(transactionRepo.count()).isEqualTo(initialTransactionRepo + 1);
	}

	@Test
	void ShouldNotTranferOnANonexistantAccount() throws Exception {

		String requestBodyOfAccount1 = """
				{
				"accountHolderName":"Haris",
				"initialBalance":5000.00
				}""";

		long initialAccountCount = accountRepository.count();
		long initialTransactionRepo = transactionRepo.count();
		MvcResult resultAccount1 = mockMvc
				.perform(post("/api/account").contentType(MediaType.APPLICATION_JSON).content(requestBodyOfAccount1))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accountHolderName").value("Haris")).andReturn();
		String account1Response = resultAccount1.getResponse().getContentAsString();
		int tempSenderId = JsonPath.read(account1Response, "$.Id");
		long senderId = tempSenderId;

		assertThat(accountRepository.count()).isEqualTo(initialAccountCount + 1);
		BigDecimal transferAmount = new BigDecimal(2000);
		String receiverId = "999";
		String requestBodyOfTransfer = """
				{
				    "senderAccountId":""" + senderId + """
				,"receiverAccountId":""" + receiverId + """
				,"amount":""" + transferAmount + """
				}""";
		String idempotencyKey = "IdempotencyKey-009";
		MvcResult transferResult1 = mockMvc
				.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON)
						.header("Idempotency-Key", idempotencyKey).content(requestBodyOfTransfer))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("Account not found: "+receiverId))
				.andReturn();

		assertThat(transactionRepo.count()).isEqualTo(initialTransactionRepo);
	}

	@Test
	void contextLoads() {
	}
}

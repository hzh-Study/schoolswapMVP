package edu.campus.schoolswap.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderApiTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void firstOrderAtomicallyReservesAListing() throws Exception {
        MockHttpSession seller = registerAndLogin("seller" + System.nanoTime(), "13800138011");
        MockHttpSession buyer = registerAndLogin("buyer" + System.nanoTime(), "13800138012");
        MockHttpSession secondBuyer = registerAndLogin("buyer" + System.nanoTime(), "13800138013");
        var listing = mvc.perform(multipart("/api/v1/listings").file(new MockMultipartFile("product", "", "application/json", """
                        {"title":"二手台灯","description":"灯光正常，使用情况良好","category":"DAILY","price":20.00,"condition":"GOOD","pickupLocation":"宿舍楼下"}
                        """.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                .header("Idempotency-Key", java.util.UUID.randomUUID().toString()).session(seller))
                .andExpect(status().isCreated()).andReturn();
        String productId = listing.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"productId\\\":\\\"([^\\\"]+)\\\".*", "$1");

        String orderKey = java.util.UUID.randomUUID().toString();
        var order = mvc.perform(post("/api/v1/orders").session(buyer).header("Idempotency-Key", orderKey).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":"%s","contactName":"买家同学","contactPhone":"13800138012","note":"今晚六点方便取吗"}
                                """.formatted(productId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_CONFIRMATION"))
                .andExpect(jsonPath("$.contactPhone").value("13800138012"))
                .andReturn();
        mvc.perform(get("/api/v1/listings/" + productId)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/orders").session(secondBuyer).header("Idempotency-Key", java.util.UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":"%s","contactName":"另一位同学","contactPhone":"13800138013","note":""}
                                """.formatted(productId)))
                .andExpect(status().isConflict());
    }

    @Test
    void orderCreationIsIdempotentAndRejectsKeyReuseForDifferentContent() throws Exception {
        MockHttpSession seller = registerAndLogin("idemseller" + System.nanoTime(), "13800138041");
        MockHttpSession buyer = registerAndLogin("idembuyer" + System.nanoTime(), "13800138042");
        String productId = createListing(seller);
        String key = java.util.UUID.randomUUID().toString();
        String body = """
                {"productId":"%s","contactName":"幂等买家","contactPhone":"13800138042","note":"约校门口"}
                """.formatted(productId);
        var first = mvc.perform(post("/api/v1/orders").session(buyer).header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn();
        String orderId = first.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"orderId\\\":\\\"([^\\\"]+)\\\".*", "$1");
        mvc.perform(post("/api/v1/orders").session(buyer).header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.orderId").value(orderId));
        mvc.perform(post("/api/v1/orders").session(buyer).header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(body.replace("约校门口", "约食堂门口")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
    }

    @Test
    void buyerAndSellerCanFollowOrderStatesAndOnlyTheyCanSeeContactDetails() throws Exception {
        MockHttpSession seller = registerAndLogin("stateseller" + System.nanoTime(), "13800138021");
        MockHttpSession buyer = registerAndLogin("statebuyer" + System.nanoTime(), "13800138022");
        MockHttpSession outsider = registerAndLogin("outsider" + System.nanoTime(), "13800138023");
        String productId = createListing(seller);
        String orderId = createOrder(buyer, productId);

        mvc.perform(get("/api/v1/orders/" + orderId).session(seller))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactPhone").value("13800138022"));
        mvc.perform(get("/api/v1/orders/" + orderId).session(outsider))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/orders/" + orderId + "/confirm").session(seller))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
        mvc.perform(post("/api/v1/orders/" + orderId + "/cancel").session(buyer))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/orders/" + orderId + "/cancel").session(seller)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"mutuallyAgreed\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mvc.perform(get("/api/v1/listings/" + productId)).andExpect(status().isOk());

        String rejectedOrderId = createOrder(buyer, productId);
        mvc.perform(post("/api/v1/orders/" + rejectedOrderId + "/cancel").session(seller))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelReason").value("seller_rejected"));
        String completedOrderId = createOrder(buyer, productId);
        mvc.perform(post("/api/v1/orders/" + completedOrderId + "/confirm").session(seller))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/orders/" + completedOrderId + "/complete").session(seller))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
        mvc.perform(get("/api/v1/listings/" + productId)).andExpect(status().isNotFound());

        String downProductId = createListing(seller);
        String downOrderId = createOrder(buyer, downProductId);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                        "/api/v1/listings/" + downProductId).session(seller))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/orders/" + downOrderId + "/cancel").session(buyer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mvc.perform(get("/api/v1/listings/" + downProductId)).andExpect(status().isNotFound());
    }

    @Test
    void concurrentBuyersCannotBothReserveTheSameProduct() throws Exception {
        MockHttpSession seller = registerAndLogin("raceseller" + System.nanoTime(), "13800138031");
        MockHttpSession firstBuyer = registerAndLogin("racebuyer" + System.nanoTime(), "13800138032");
        MockHttpSession secondBuyer = registerAndLogin("racebuyer" + System.nanoTime(), "13800138033");
        String productId = createListing(seller);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2), new ThreadPoolExecutor.CallerRunsPolicy())) {
            Future<Integer> first = pool.submit(() -> createAtSameTime(firstBuyer, productId, ready, start));
            Future<Integer> second = pool.submit(() -> createAtSameTime(secondBuyer, productId, ready, start));
            org.junit.jupiter.api.Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            int firstStatus = first.get(10, TimeUnit.SECONDS);
            int secondStatus = second.get(10, TimeUnit.SECONDS);
            org.junit.jupiter.api.Assertions.assertTrue(
                    (firstStatus == 201 && secondStatus == 409) || (firstStatus == 409 && secondStatus == 201),
                    "expected one order and one conflict, got " + firstStatus + " and " + secondStatus);
        }
    }

    @Test
    void concurrentRetriesWithSameIdempotencyKeyReturnTheSameOrder() throws Exception {
        MockHttpSession seller = registerAndLogin("retryorderseller" + System.nanoTime(), "13800138051");
        MockHttpSession buyer = registerAndLogin("retryorderbuyer" + System.nanoTime(), "13800138052");
        String productId = createListing(seller);
        String requestId = java.util.UUID.randomUUID().toString();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2), new ThreadPoolExecutor.CallerRunsPolicy())) {
            Future<String> first = pool.submit(() -> createOrderAtSameTime(buyer, productId, requestId, ready, start));
            Future<String> second = pool.submit(() -> createOrderAtSameTime(buyer, productId, requestId, ready, start));
            org.junit.jupiter.api.Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            String firstOrderId = first.get(10, TimeUnit.SECONDS);
            String secondOrderId = second.get(10, TimeUnit.SECONDS);
            org.junit.jupiter.api.Assertions.assertEquals(firstOrderId, secondOrderId);
        }
    }

    private int createAtSameTime(MockHttpSession buyer, String productId,
                                 CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("concurrency test start timed out");
        return mvc.perform(post("/api/v1/orders").session(buyer).contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .content("""
                                {"productId":"%s","contactName":"并发买家","contactPhone":"13800138032","note":""}
                                """.formatted(productId)))
                .andReturn().getResponse().getStatus();
    }

    private String createOrderAtSameTime(MockHttpSession buyer, String productId, String requestId,
                                         CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("concurrency test start timed out");
        var response = mvc.perform(post("/api/v1/orders").session(buyer).header("Idempotency-Key", requestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":"%s","contactName":"并发重试买家","contactPhone":"13800138052","note":"同一请求重试"}
                                """.formatted(productId)))
                .andReturn().getResponse();
        org.junit.jupiter.api.Assertions.assertEquals(201, response.getStatus(), response.getContentAsString());
        return response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"orderId\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String createListing(MockHttpSession seller) throws Exception {
        var result = mvc.perform(multipart("/api/v1/listings").file(new MockMultipartFile("product", "", "application/json", """
                        {"title":"校园收纳盒","description":"干净完整，适合宿舍收纳","category":"DAILY","price":10.00,"condition":"GOOD","pickupLocation":"食堂旁"}
                        """.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                .header("Idempotency-Key", java.util.UUID.randomUUID().toString()).session(seller))
                .andExpect(status().isCreated()).andReturn();
        return result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"productId\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String createOrder(MockHttpSession buyer, String productId) throws Exception {
        var result = mvc.perform(post("/api/v1/orders").session(buyer).contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .content("""
                                {"productId":"%s","contactName":"买家同学","contactPhone":"13800138022","note":"约校门口见"}
                                """.formatted(productId)))
                .andExpect(status().isCreated()).andReturn();
        return result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"orderId\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private MockHttpSession registerAndLogin(String username, String phone) throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!","displayName":"订单同学","phone":"%s"}
                                """.formatted(username, phone)))
                .andExpect(status().isCreated());
        return (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!"}
                                """.formatted(username)))
                .andReturn().getRequest().getSession(false);
    }
}

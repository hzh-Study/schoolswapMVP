package edu.campus.schoolswap.listing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class ListingApiTest {
    private static final String ADMIN_PASSWORD = java.util.Objects.requireNonNull(
            System.getenv("SCHOOLSWAP_ADMIN_PASSWORD"), "SCHOOLSWAP_ADMIN_PASSWORD must be set for tests");

    @Autowired
    private MockMvc mvc;

    @Test
    void loggedInStudentCanPublishAListing() throws Exception {
        String username = "seller" + System.nanoTime();
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!","displayName":"卖家","phone":"13800138005"}
                                """.formatted(username)))
                .andExpect(status().isCreated());
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!"}
                                """.formatted(username)))
                .andReturn().getRequest().getSession(false);
        MockMultipartFile product = new MockMultipartFile("product", "", "application/json", """
                {"title":"Java程序设计教材","description":"九成新，适合软件工程课程","category":"TEXTBOOK","price":28.50,"condition":"GOOD","pickupLocation":"图书馆门口"}
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        String requestId = java.util.UUID.randomUUID().toString();
        mvc.perform(multipart("/api/v1/listings").file(product)
                        .header("Idempotency-Key", "not-a-uuid").session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
        var created = mvc.perform(multipart("/api/v1/listings").file(product)
                        .header("Idempotency-Key", requestId).session(session))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java程序设计教材"))
                .andExpect(jsonPath("$.status").value("ON_SALE"))
                .andExpect(jsonPath("$.images").isArray())
                .andReturn();
        mvc.perform(get("/api/v1/listings?keyword=Java&category=TEXTBOOK&minPrice=20&maxPrice=30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list[0].title").value("Java程序设计教材"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/v1/listings?keyword=不存在的商品"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list").isEmpty());
        mvc.perform(get("/api/v1/listings?page=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/listings?size=101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/listings?minPrice=50&maxPrice=10")).andExpect(status().isBadRequest());

        String productId = created.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"productId\\\":\\\"([^\\\"]+)\\\".*", "$1");
        mvc.perform(multipart("/api/v1/listings").file(product)
                        .header("Idempotency-Key", requestId).session(session))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(productId));
        mvc.perform(multipart("/api/v1/listings").file(productPart("另一个标题", "28.50"))
                        .header("Idempotency-Key", requestId).session(session))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
        mvc.perform(get("/api/v1/listings?keyword=Java程序设计教材"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list.length()").value(1));
        MockMultipartFile updatedProduct = new MockMultipartFile("product", "", "application/json", """
                {"title":"Java程序设计教材更新版","description":"九成新，适合软件工程课程","category":"TEXTBOOK","price":25.00,"condition":"GOOD","pickupLocation":"图书馆门口"}
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(
                                org.springframework.http.HttpMethod.PUT, "/api/v1/listings/" + productId)
                        .file(updatedProduct).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java程序设计教材更新版"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/listings/" + productId)
                        .session(session))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/listings?keyword=Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list").isEmpty());
    }

    @Test
    void productImagesAreStoredAndInvalidImagesAreRejected() throws Exception {
        String username = "imageuser" + System.nanoTime();
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!","displayName":"图片用户","phone":"13800138006"}
                                """.formatted(username)))
                .andExpect(status().isCreated());
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!"}
                                """.formatted(username)))
                .andReturn().getRequest().getSession(false);
        MockMultipartFile product = productPart("相机包", "18.00");
        byte[] png = tinyPng();
        var created = mvc.perform(multipart("/api/v1/listings").file(product)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .file(new MockMultipartFile("images", "one.png", "image/png", png)).session(session))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.images.length()").value(1))
                .andReturn();
        String imageUrl = com.jayway.jsonpath.JsonPath.read(
                created.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8), "$.images[0]");
        mvc.perform(get(imageUrl)).andExpect(status().isOk());

        mvc.perform(multipart("/api/v1/listings").file(product)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .file(new MockMultipartFile("images", "bad.txt", "text/plain", "not an image".getBytes()))
                        .session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_IMAGE"));
    }

    @Test
    void concurrentRetriesWithSameIdempotencyKeyReturnTheSameListing() throws Exception {
        MockHttpSession seller = registerAndLogin("retrylisting" + System.nanoTime(), "13800138061");
        MockMultipartFile product = productPart("并发重试商品", "23.00");
        String requestId = java.util.UUID.randomUUID().toString();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2), new ThreadPoolExecutor.CallerRunsPolicy())) {
            Future<String> first = pool.submit(() -> createListingAtSameTime(seller, product, requestId, ready, start));
            Future<String> second = pool.submit(() -> createListingAtSameTime(seller, product, requestId, ready, start));
            org.junit.jupiter.api.Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            org.junit.jupiter.api.Assertions.assertEquals(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void onlyTheOwnerOrAdminCanTakeDownAListing() throws Exception {
        MockHttpSession seller = registerAndLogin("owner" + System.nanoTime(), "13800138007");
        MockHttpSession otherUser = registerAndLogin("other" + System.nanoTime(), "13800138008");
        MockHttpSession admin = (MockHttpSession) mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"%s"}
                                """.formatted(ADMIN_PASSWORD)))
                .andReturn().getRequest().getSession(false);
        var created = mvc.perform(multipart("/api/v1/listings").file(productPart("迷你风扇", "12.00"))
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString()).session(seller))
                .andExpect(status().isCreated()).andReturn();
        String productId = created.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"productId\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/listings/" + productId)
                        .session(otherUser))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/listings/" + productId + "/takedown").session(admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/listings/" + productId)).andExpect(status().isNotFound());
    }

    private MockMultipartFile productPart(String title, String price) {
        return new MockMultipartFile("product", "", "application/json", """
                {"title":"%s","description":"功能正常，外观有轻微使用痕迹","category":"OTHER","price":%s,"condition":"GOOD","pickupLocation":"东门"}
                """.formatted(title, price).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private String createListingAtSameTime(MockHttpSession seller, MockMultipartFile product, String requestId,
                                           CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("concurrency test start timed out");
        var response = mvc.perform(multipart("/api/v1/listings").file(product)
                        .header("Idempotency-Key", requestId).session(seller))
                .andReturn().getResponse();
        org.junit.jupiter.api.Assertions.assertEquals(201, response.getStatus(), response.getContentAsString());
        return response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?s).*\\\"productId\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private MockHttpSession registerAndLogin(String username, String phone) throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!","displayName":"测试用户","phone":"%s"}
                                """.formatted(username, phone)))
                .andExpect(status().isCreated());
        return (MockHttpSession) mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"CampusPass9!"}
                                """.formatted(username)))
                .andReturn().getRequest().getSession(false);
    }

    private byte[] tinyPng() throws Exception {
        var image = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", bytes);
        return bytes.toByteArray();
    }
}

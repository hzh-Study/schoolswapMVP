package edu.campus.schoolswap.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class DemoDataBootstrap implements ApplicationRunner {
    private static final String USER_PASSWORD = "DemoUser123!";
    private static final String ADMIN_PASSWORD = "DemoAdmin123!";
    private final JdbcTemplate jdbc;
    private final boolean enabled;

    public DemoDataBootstrap(JdbcTemplate jdbc, @Value("${app.demo-data.enabled:false}") boolean enabled) {
        this.jdbc = jdbc;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) return;

        seedUser("demo_buyer", "林同学", "13800000001", 0, USER_PASSWORD);
        seedUser("demo_seller", "陈同学", "13800000002", 0, USER_PASSWORD);
        seedUser("demo_seller2", "周同学", "13800000003", 0, USER_PASSWORD);
        seedUser("demo_admin", "演示管理员", "13800000004", 1, ADMIN_PASSWORD);

        seedProduct("book-math", "demo_seller", "高等数学教材（第七版）", "课程结束转让，笔记整洁，少量划线，不影响阅读。", "TEXTBOOK", "28.00", "GOOD", "东区食堂门口", 0);
        seedProduct("calculator", "demo_seller", "卡西欧科学计算器", "功能正常，适合工程数学和考试使用，附保护套。", "ELECTRONICS", "65.00", "LIKE_NEW", "图书馆一楼", 0);
        seedProduct("desk-lamp", "demo_seller", "可调光护眼台灯", "三档亮度，USB 供电，宿舍自习很方便。", "DAILY", "32.00", "GOOD", "一号宿舍楼下", 0);
        seedProduct("storage-rack", "demo_seller2", "桌面收纳架", "木质双层收纳架，拆装方便，桌面空间更整洁。", "DAILY", "24.00", "LIKE_NEW", "南门快递点", 0);
        seedProduct("mouse", "demo_seller2", "无线静音鼠标", "2.4G 接收器齐全，电池仓和滚轮状态正常。", "ELECTRONICS", "39.00", "GOOD", "二食堂门口", 0);
        seedProduct("keyboard", "demo_buyer", "87 键机械键盘", "青轴，按键全部正常，附拔键器和备用键帽。", "ELECTRONICS", "120.00", "GOOD", "西区宿舍楼下", 0);
        seedProduct("bottle", "demo_buyer", "简约保温杯", "容量 500ml，保温效果正常，已清洁消毒。", "DAILY", "18.00", "LIKE_NEW", "校内咖啡店", 0);
        seedProduct("racket", "demo_seller", "羽毛球拍一支", "适合入门练习，拍线完好，可在体育馆附近面交。", "OTHER", "45.00", "GOOD", "体育馆北门", 0);
        seedProduct("reserved-pending", "demo_seller", "英语四级真题合集", "近年真题和听力资料，按年份整理。", "TEXTBOOK", "20.00", "GOOD", "东区食堂门口", 3);
        seedProduct("reserved-confirmed", "demo_seller2", "宿舍小风扇", "三档风速，声音轻，附原装 USB 线。", "DAILY", "26.00", "LIKE_NEW", "南门快递点", 3);
        seedProduct("sold-complete", "demo_seller2", "24 英寸显示器", "1080p 显示器，接口正常，支架和电源线齐全。", "ELECTRONICS", "260.00", "GOOD", "二食堂门口", 1);
        seedProduct("cancelled-restored", "demo_seller", "平板电脑保护壳", "适配 11 英寸平板，磁吸支架功能正常。", "ELECTRONICS", "22.00", "GOOD", "图书馆一楼", 0);

        seedOrder("order-pending", "reserved-pending", "demo_buyer", "demo_seller", 0, "想约周三下午在东区食堂取货。");
        seedOrder("order-confirmed", "reserved-confirmed", "demo_seller", "demo_seller2", 1, "已约好明天下午在南门面交。");
        seedOrder("order-complete", "sold-complete", "demo_buyer", "demo_seller2", 2, "已完成校园面交。");
        seedOrder("order-cancelled", "cancelled-restored", "demo_buyer", "demo_seller", 3, "时间不合适，双方取消。");
    }

    private void seedUser(String username, String displayName, String phone, int role, String password) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM ss_user WHERE username = ? AND is_deleted = 0", Integer.class, username);
        if (count != null && count > 0) return;
        jdbc.update("INSERT INTO ss_user (user_id, username, password_hash, display_name, phone, role, account_status, is_deleted) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 0, 0)",
                id("user:" + username), username, new BCryptPasswordEncoder().encode(password), displayName, phone, role);
    }

    private void seedProduct(String key, String seller, String title, String description, String category,
                             String price, String condition, String pickupLocation, int status) {
        String productId = id("product:" + key);
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM ss_product WHERE product_id = ? AND is_deleted = 0", Integer.class, productId);
        if (count != null && count > 0) return;
        jdbc.update("INSERT INTO ss_product (product_id, seller_id, request_id, request_fingerprint, title, description, " +
                        "category, price, product_condition, pickup_location, product_status, is_deleted) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)",
                productId, userId(seller), id("product-request:" + key), fingerprint("product:" + key), title,
                description, category, new BigDecimal(price), condition, pickupLocation, status);
    }

    private void seedOrder(String key, String productKey, String buyer, String seller, int status, String note) {
        String orderId = id("order:" + key);
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM ss_order WHERE order_id = ? AND is_deleted = 0", Integer.class, orderId);
        if (count != null && count > 0) return;
        String productId = id("product:" + productKey);
        BigDecimal price = jdbc.queryForObject("SELECT price FROM ss_product WHERE product_id = ?", BigDecimal.class, productId);
        jdbc.update("INSERT INTO ss_order (order_id, product_id, buyer_id, seller_id, product_price, contact_name, contact_phone, " +
                        "note, request_id, request_fingerprint, order_status, cancel_reason, is_deleted) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)",
                orderId, productId, userId(buyer), userId(seller), price,
                displayName(buyer), phone(buyer), note, id("order-request:" + key), fingerprint("order:" + key), status,
                status == 3 ? "buyer_cancelled" : "");
    }

    private String displayName(String username) {
        return jdbc.queryForObject("SELECT display_name FROM ss_user WHERE username = ?", String.class, username);
    }

    private String userId(String username) {
        return jdbc.queryForObject("SELECT user_id FROM ss_user WHERE username = ? AND is_deleted = 0", String.class, username);
    }

    private String phone(String username) {
        return jdbc.queryForObject("SELECT phone FROM ss_user WHERE username = ?", String.class, username);
    }

    private static String id(String value) {
        return UUID.nameUUIDFromBytes(("schoolswap-demo:" + value).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private static String fingerprint(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}

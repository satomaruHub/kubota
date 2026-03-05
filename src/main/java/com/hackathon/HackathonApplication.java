package com.hackathon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * アプリケーションのエントリポイント。
 */
@SpringBootApplication
public class HackathonApplication {

    /** アプリケーションで使用するタイムゾーン（日本時間） */
    private static final String APP_TIMEZONE = "Asia/Tokyo";

    /**
     * Spring Boot アプリケーションを起動する。
     *
     * @param args コマンドライン引数
     */
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(APP_TIMEZONE));
        SpringApplication.run(HackathonApplication.class, args);
    }
}

package com.example.notice;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/** 自動構成は、条件の付いた、ふつうの設定クラス */
@AutoConfiguration
@ConditionalOnProperty(name = "notice.enabled", havingValue = "true", matchIfMissing = true)
public class NoticeAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    NoticeSender consoleNoticeSender() {
        return () -> "コンソールに出す(自動構成の既定)";
    }
}

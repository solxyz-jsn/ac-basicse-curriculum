package com.example.orders;

import com.example.notice.NoticeSender;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

@Component
class Demo implements CommandLineRunner {
    /** 100 近くあるので、説明に使うものだけを出す。引数に all を付けると、全部出す */
    private static final List<String> SHOWN = List.of("NoticeAutoConfiguration", "#consoleNoticeSender",
            ".DispatcherServletAutoConfiguration", ".TomcatServletWebServerAutoConfiguration",
            ".TomcatReactiveWebServerAutoConfiguration");

    private final ObjectProvider<NoticeSender> sender;
    private final ConfigurableApplicationContext context;

    Demo(ObjectProvider<NoticeSender> sender, ConfigurableApplicationContext context) {
        this.sender = sender;
        this.context = context;
    }

    @Override
    public void run(String... args) {
        NoticeSender bean = sender.getIfAvailable();
        System.out.println("お知らせ: " + (bean == null ? "(Bean がない)" : bean.name()));

        // --debug を付けたときに出る判定の記録を、自分で読んで出す
        Map<String, Boolean> all = new TreeMap<>();
        ConditionEvaluationReport.get(context.getBeanFactory()).getConditionAndOutcomesBySource()
                .forEach((source, outcomes) -> all.put(source, outcomes.isFullMatch()));
        all.forEach((source, match) -> {
            if (List.of(args).contains("all") || SHOWN.stream().anyMatch(source::endsWith)) {
                System.out.println((match ? "○ " : "× ") + source.substring(source.lastIndexOf('.') + 1));
            }
        });
    }
}

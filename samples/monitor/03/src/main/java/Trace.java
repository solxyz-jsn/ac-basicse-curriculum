import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapGetter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Comparator;
import java.util.List;

/** 受注サービスが在庫サービスを呼ぶ。どちらの処理時間も、1 つのトレースにつながるかを見る */
public class Trace {
    // 記録を、本来は収集サーバーへ送る。ここではメモリにためて、最後に印字する
    static final InMemorySpanExporter exporter = InMemorySpanExporter.create();
    static final OpenTelemetry otel = OpenTelemetrySdk.builder()
            .setTracerProvider(SdkTracerProvider.builder().addSpanProcessor(SimpleSpanProcessor.create(exporter)).build())
            .setPropagators(ContextPropagators.create(W3CTraceContextPropagator.getInstance()))
            .build();
    static final Tracer tracer = otel.getTracer("sample");
    static boolean propagate;

    public static void main(String[] args) throws Exception {
        HttpServer stock = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        stock.createContext("/stock", Trace::stock);
        stock.start();
        String url = "http://127.0.0.1:" + stock.getAddress().getPort() + "/stock";
        for (boolean on : List.of(false, true)) {
            propagate = on;
            exporter.reset();
            order(url);
            Thread.sleep(100);  // 在庫サービスの側の記録が終わるのを待つ
            print(on ? "traceparent を付けて呼ぶ" : "付けずに呼ぶ");
        }
        stock.stop(0);
    }

    // #region order
    /** 受注サービス */
    static void order(String url) throws Exception {
        Span span = tracer.spanBuilder("POST /orders").setSpanKind(SpanKind.SERVER).startSpan();
        try (Scope scope = span.makeCurrent()) {  // この中で始めた区間は、自動で子になる
            step("与信の確認", 40);
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url));
            if (propagate) {  // 今のトレースの番号を、ヘッダーに書き込む
                otel.getPropagators().getTextMapPropagator().inject(Context.current(), request, HttpRequest.Builder::header);
            }
            HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
            step("受注の登録", 20);
        } finally {
            span.end();
        }
    }
    // #endregion order

    // #region stock
    /** 在庫サービス。別のサーバーにあるつもり */
    static void stock(HttpExchange exchange) throws java.io.IOException {
        // 届いたヘッダーから、呼び出し元のトレースの番号を取り出す
        Context parent = otel.getPropagators().getTextMapPropagator().extract(Context.root(), exchange, HEADERS);
        Span span = tracer.spanBuilder("GET /stock").setSpanKind(SpanKind.SERVER).setParent(parent).startSpan();
        try (Scope scope = span.makeCurrent()) {
            step("行のロックを待つ", 300);
        } finally {
            span.end();
        }
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }
    // #endregion stock

    static final TextMapGetter<HttpExchange> HEADERS = new TextMapGetter<>() {
        @Override
        public Iterable<String> keys(HttpExchange exchange) { return exchange.getRequestHeaders().keySet(); }

        @Override
        public String get(HttpExchange exchange, String key) { return exchange.getRequestHeaders().getFirst(key); }
    };

    static void step(String name, long millis) {
        Span span = tracer.spanBuilder(name).startSpan();
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            span.setStatus(StatusCode.ERROR);
            Thread.currentThread().interrupt();
        } finally {
            span.end();
        }
    }

    static void print(String title) {
        List<SpanData> spans = exporter.getFinishedSpanItems().stream()
                .sorted(Comparator.comparingLong(SpanData::getStartEpochNanos)).toList();
        System.out.println("== " + title);
        System.out.println("トレースの数: " + spans.stream().map(SpanData::getTraceId).distinct().count());
        spans.stream().filter(s -> !s.getParentSpanContext().isValid()).forEach(root -> tree(spans, root, ""));
    }

    static void tree(List<SpanData> spans, SpanData span, String indent) {
        // 毎回少し変わるので、10 ミリ秒単位で切り捨てる
        long millis = (span.getEndEpochNanos() - span.getStartEpochNanos()) / 10_000_000 * 10;
        System.out.println(indent + span.getName());
        System.err.println(indent + "  約 " + millis + " ミリ秒 trace=" + span.getTraceId());
        spans.stream().filter(s -> s.getParentSpanId().equals(span.getSpanId())).forEach(s -> tree(spans, s, indent + "  "));
    }
}

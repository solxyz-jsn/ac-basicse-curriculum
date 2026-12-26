package com.example.api;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** お知らせの一覧。新しい順に、2 件ずつ返す */
@RestController
public class ItemController {
    record Item(int id, String title) {
    }

    record OffsetPage(List<Item> items, int total) {
    }

    record CursorPage(List<Item> items, String nextCursor) {
    }

    private static final int SIZE = 2;
    private final List<Item> items = new CopyOnWriteArrayList<>(List.of(
            new Item(1, "お知らせ 1"), new Item(2, "お知らせ 2"), new Item(3, "お知らせ 3"),
            new Item(4, "お知らせ 4"), new Item(5, "お知らせ 5")));

    private List<Item> newestFirst() {
        return items.stream().sorted(Comparator.comparing(Item::id).reversed()).toList();
    }

    /** 練習用。一覧を見ている途中に、新しいものが増える */
    @PostMapping("/practice/items")
    Item add() {
        Item item = new Item(items.size() + 1, "お知らせ " + (items.size() + 1));
        items.add(item);
        return item;
    }

    // #region offset
    /** 何ページ目か、で指定する */
    @GetMapping("/items-by-page")
    OffsetPage byPage(@RequestParam(defaultValue = "1") int page) {
        List<Item> found = newestFirst().stream().skip((long) (page - 1) * SIZE).limit(SIZE).toList();
        return new OffsetPage(found, items.size());
    }
    // #endregion offset

    // #region cursor
    /** 前のページの最後のもの、の続きを返す */
    @GetMapping("/items")
    CursorPage byCursor(@RequestParam(required = false) String cursor) {
        int before = cursor == null ? Integer.MAX_VALUE : decode(cursor);
        List<Item> found = newestFirst().stream().filter(i -> i.id() < before).limit(SIZE + 1).toList();
        // 1 件多く取り、あれば「続きがある」と分かる
        boolean hasNext = found.size() > SIZE;
        List<Item> result = hasNext ? found.subList(0, SIZE) : found;
        return new CursorPage(result, hasNext ? encode(result.getLast().id()) : null);
    }

    private static String encode(int id) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(("id:" + id).getBytes(StandardCharsets.UTF_8));
    }

    private static int decode(String cursor) {
        try {
            return Integer.parseInt(new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8).substring(3));
        } catch (RuntimeException e) {
            throw new ApiException(400, "INVALID_CURSOR", "cursor の値が正しくありません");
        }
    }
    // #endregion cursor
}

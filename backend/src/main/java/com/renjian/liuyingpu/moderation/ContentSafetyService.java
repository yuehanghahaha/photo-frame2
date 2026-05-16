package com.renjian.liuyingpu.moderation;

import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.ErrorCode;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ContentSafetyService {
    private static final List<String> DEFAULT_BLOCK_WORDS = List.of(
            "赌博",
            "色情",
            "诈骗",
            "暴恐",
            "违禁品"
    );

    public void ensureTextSafe(String scene, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        String normalized = text.toLowerCase(Locale.ROOT);
        for (String word : DEFAULT_BLOCK_WORDS) {
            if (normalized.contains(word.toLowerCase(Locale.ROOT))) {
                throw new BizException(ErrorCode.SYS_BAD_REQUEST, Map.of(
                        "scene", scene,
                        "reason", "content_safety_blocked",
                        "word", word
                ));
            }
        }
    }
}

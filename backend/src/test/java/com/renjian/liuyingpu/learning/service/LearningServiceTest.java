package com.renjian.liuyingpu.learning.service;

import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUser;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.community.entity.Interaction;
import com.renjian.liuyingpu.community.mapper.InteractionMapper;
import com.renjian.liuyingpu.learning.entity.LearningArticle;
import com.renjian.liuyingpu.learning.mapper.LearningArticleMapper;
import com.renjian.liuyingpu.learning.mapper.LearningCategoryMapper;
import com.renjian.liuyingpu.moderation.ContentSafetyService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningServiceTest {
    @Mock
    private LearningCategoryMapper categoryMapper;

    @Mock
    private LearningArticleMapper articleMapper;

    @Mock
    private InteractionMapper interactionMapper;

    private LearningService learningService;

    @BeforeEach
    void setUp() {
        learningService = new LearningService(categoryMapper, articleMapper, interactionMapper, new ContentSafetyService());
        CurrentUserContext.set(new CurrentUser(1000001L, null, true));
    }

    @AfterEach
    void tearDown() {
        CurrentUserContext.clear();
    }

    @Test
    void likeArticleCreatesInteractionAndBumpsCounter() {
        LearningArticle article = article(1L, 0L, 0L);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(interactionMapper.selectOne(any())).thenReturn(null);

        Map<String, Object> result = learningService.interactArticle(1L, "like", true);

        ArgumentCaptor<Interaction> captor = ArgumentCaptor.forClass(Interaction.class);
        verify(interactionMapper).insert(captor.capture());
        verify(articleMapper).updateById(article);
        assertEquals("LEARNING_ARTICLE", captor.getValue().getTargetType());
        assertEquals("LIKE", captor.getValue().getActionType());
        assertEquals(1L, article.getLikeCount());
        assertTrue((Boolean) result.get("enabled"));
        assertTrue((Boolean) result.get("changed"));
        assertEquals(1L, result.get("likeCount"));
    }

    @Test
    void duplicateLikeIsIdempotent() {
        LearningArticle article = article(1L, 0L, 0L);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(interactionMapper.selectOne(any())).thenReturn(null);
        when(interactionMapper.insert(any(Interaction.class))).thenThrow(new DuplicateKeyException("duplicated"));

        Map<String, Object> result = learningService.interactArticle(1L, "LIKE", true);

        verify(articleMapper, never()).updateById(any(LearningArticle.class));
        assertEquals(0L, article.getLikeCount());
        assertTrue((Boolean) result.get("enabled"));
        assertFalse((Boolean) result.get("changed"));
    }

    @Test
    void unfavoriteArticleDeletesInteractionAndKeepsCounterNonNegative() {
        LearningArticle article = article(1L, 0L, 1L);
        Interaction existing = new Interaction();
        existing.setId(9L);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(interactionMapper.selectOne(any())).thenReturn(existing);

        Map<String, Object> result = learningService.interactArticle(1L, "FAVORITE", false);

        verify(interactionMapper).deleteById(9L);
        verify(articleMapper).updateById(article);
        assertEquals(0L, article.getFavoriteCount());
        assertFalse((Boolean) result.get("enabled"));
        assertTrue((Boolean) result.get("changed"));
    }

    @Test
    void missingArticleReturnsDomainErrorCode() {
        when(articleMapper.selectById(404L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> learningService.interactArticle(404L, "LIKE", true));

        assertEquals(ErrorCode.LEARNING_NOT_FOUND, exception.errorCode());
    }

    private LearningArticle article(Long id, Long likeCount, Long favoriteCount) {
        LearningArticle article = new LearningArticle();
        article.setId(id);
        article.setStatus("PUBLISHED");
        article.setLikeCount(likeCount);
        article.setFavoriteCount(favoriteCount);
        article.setHotScore(BigDecimal.ZERO);
        return article;
    }
}

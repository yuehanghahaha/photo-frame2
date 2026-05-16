package com.renjian.liuyingpu.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.community.entity.Follow;
import com.renjian.liuyingpu.community.mapper.FollowMapper;
import com.renjian.liuyingpu.user.entity.ForceUpgrade;
import com.renjian.liuyingpu.user.entity.User;
import com.renjian.liuyingpu.user.mapper.ForceUpgradeMapper;
import com.renjian.liuyingpu.user.mapper.UserMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.Map;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final FollowMapper followMapper;
    private final ForceUpgradeMapper forceUpgradeMapper;

    public UserService(UserMapper userMapper, FollowMapper followMapper, ForceUpgradeMapper forceUpgradeMapper) {
        this.userMapper = userMapper;
        this.followMapper = followMapper;
        this.forceUpgradeMapper = forceUpgradeMapper;
    }

    public User current() {
        return detail(currentUserId());
    }

    public User detail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getDeletedAt() != null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND, Map.of("userId", userId));
        }
        return user;
    }

    public Page<User> adminList(String keyword, String status, int page, int size) {
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<User>()
                .isNull(User::getDeletedAt)
                .orderByDesc(User::getUpdatedAt);
        if (keyword != null && !keyword.isBlank()) {
            query.and(q -> q.like(User::getNickname, keyword).or().like(User::getPhone, keyword));
        }
        if (status != null && !status.isBlank()) {
            query.eq(User::getStatus, status);
        }
        return userMapper.selectPage(Page.of(page, size), query);
    }

    @Transactional
    public User updateStatus(Long userId, String status) {
        User user = detail(userId);
        user.setStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return user;
    }

    @Transactional
    public Map<String, Object> follow(Long followeeId, boolean following) {
        Long followerId = currentUserId();
        if (followerId.equals(followeeId)) {
            throw new BizException(ErrorCode.SYS_STATE_CONFLICT, Map.of("followeeId", followeeId));
        }
        detail(followeeId);
        Follow existing = followMapper.selectOne(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFolloweeId, followeeId));
        LocalDateTime now = LocalDateTime.now();
        if (following) {
            if (existing == null) {
                Follow follow = new Follow();
                follow.setFollowerId(followerId);
                follow.setFolloweeId(followeeId);
                follow.setStatus("ACTIVE");
                follow.setCreatedAt(now);
                follow.setUpdatedAt(now);
                followMapper.insert(follow);
                updateFollowCounters(followerId, followeeId, 1);
            } else if (!"ACTIVE".equals(existing.getStatus())) {
                existing.setStatus("ACTIVE");
                existing.setUpdatedAt(now);
                followMapper.updateById(existing);
                updateFollowCounters(followerId, followeeId, 1);
            }
        } else if (existing != null && "ACTIVE".equals(existing.getStatus())) {
            existing.setStatus("CANCELLED");
            existing.setUpdatedAt(now);
            followMapper.updateById(existing);
            updateFollowCounters(followerId, followeeId, -1);
        }
        return Map.of("followeeId", followeeId, "following", following);
    }

    @Transactional
    public User forceUpgrade(Long targetUserId) {
        Long fromUserId = currentUserId();
        if (fromUserId.equals(targetUserId)) {
            throw new BizException(ErrorCode.FORCE_SELF_NOT_ALLOWED, Map.of("targetUserId", targetUserId));
        }
        User target = detail(targetUserId);
        String weekKey = weekKey(LocalDateTime.now());
        ForceUpgrade upgrade = new ForceUpgrade();
        upgrade.setFromUserId(fromUserId);
        upgrade.setToUserId(targetUserId);
        upgrade.setWeekKey(weekKey);
        upgrade.setPoints(1);
        upgrade.setCreatedAt(LocalDateTime.now());
        try {
            forceUpgradeMapper.insert(upgrade);
        } catch (DuplicateKeyException ex) {
            throw new BizException(ErrorCode.FORCE_WEEKLY_DUPLICATED, Map.of("targetUserId", targetUserId, "weekKey", weekKey));
        }
        long points = safe(target.getForcePoints()) + 1;
        target.setForcePoints(points);
        target.setForceLevel(forceLevel(points));
        target.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(target);
        return target;
    }

    public Long currentUserId() {
        Long userId = CurrentUserContext.get().userId();
        return userId == null ? 1000001L : userId;
    }

    private String weekKey(LocalDateTime now) {
        WeekFields weekFields = WeekFields.of(Locale.CHINA);
        int week = now.get(weekFields.weekOfWeekBasedYear());
        int year = now.get(weekFields.weekBasedYear());
        return year + "W" + String.format("%02d", week);
    }

    private int forceLevel(long points) {
        if (points >= 100000) return 9;
        if (points >= 10000) return 8;
        if (points >= 5000) return 7;
        if (points >= 2000) return 6;
        if (points >= 1000) return 5;
        if (points >= 500) return 4;
        if (points >= 100) return 3;
        if (points >= 10) return 2;
        return 1;
    }

    private void updateFollowCounters(Long followerId, Long followeeId, int delta) {
        LocalDateTime now = LocalDateTime.now();
        String followingSql = "following_count = GREATEST(COALESCE(following_count, 0) + (" + delta + "), 0)";
        String followerSql = "follower_count = GREATEST(COALESCE(follower_count, 0) + (" + delta + "), 0)";
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, followerId)
                .setSql(followingSql)
                .set(User::getUpdatedAt, now));
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, followeeId)
                .setSql(followerSql)
                .set(User::getUpdatedAt, now));
    }

    private long safe(Long value) {
        return value == null ? 0L : value;
    }
}

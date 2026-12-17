package com.lynhansmp.rpg.entity;

import org.joml.Vector3f;

/** Entity cung cấp danh sách các điểm hit để vẽ nhiều lớp "magic circle" cùng lúc. */
public interface HitboxShieldTracker {
    /** Thời gian hiển thị mỗi lớp magic circle sau khi hitbox phụ bị trúng (ticks). 10 ticks = 0.5 giây. */
    int SHIELD_DURATION = 10;
    /** Số lớp magic circle tối đa hiển thị đồng thời. */
    int MAX_SHIELDS = 8;

    /** Index hitbox phụ của slot (dùng để refresh đúng slot khi đánh lại cùng part), -1 nếu trống. */
    int getShieldHitboxIndex(int slot);

    /** Vị trí điểm hit của slot, dạng offset tương đối so với vị trí entity. */
    Vector3f getShieldHitOffset(int slot);

    /** Pháp tuyến mặt phẳng của slot (hướng từ điểm hit về phía player/nguồn đánh). */
    Vector3f getShieldNormal(int slot);

    /** Lượng damage thực tế đã gây ra cho hitbox này (dùng để scale kích thước vòng tròn). */
    float getShieldDamage(int slot);

    int getShieldTicks(int slot);
}

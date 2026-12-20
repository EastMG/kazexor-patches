/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/** Prefer the window that owns the menu before consulting global activity tracking. */
final class MenuOwner {
    private MenuOwner() {}

    static Context resolve(Object menu) {
        Context fallback = null;
        if (menu != null) {
            for (String name : new String[]{"getContext", "P5"}) {
                try {
                    Method getter = ZaloReflectCache.findMethod(menu.getClass(), name);
                    if (getter == null || Modifier.isStatic(getter.getModifiers())
                            || !Context.class.isAssignableFrom(getter.getReturnType())) continue;
                    Context candidate = (Context) getter.invoke(menu);
                    Activity owner = ZaloEnv.activityOf(candidate);
                    if (owner == null) {
                        if (fallback == null) fallback = candidate;
                    } else if (!owner.isFinishing() && !owner.isDestroyed()) return owner;
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Some host versions only expose a context field.
                }
            }
            for (Class<?> type = menu.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || !Context.class.isAssignableFrom(field.getType())) continue;
                    try {
                        field.setAccessible(true);
                        Context candidate = (Context) field.get(menu);
                        Activity owner = ZaloEnv.activityOf(candidate);
                        if (owner == null) {
                            if (fallback == null) fallback = candidate;
                        } else if (!owner.isFinishing() && !owner.isDestroyed()) return owner;
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        // Keep looking when one field is inaccessible.
                    }
                }
            }
        }
        Activity top = ZaloEnv.topActivity(fallback);
        if (top != null) return top;
        return fallback != null ? fallback : ZaloEnv.appContext(Patch.CORE);
    }
}

package dev.valkyr.client.util;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts clicks by polling GLFW every frame (no mixins needed). */
public class Cps {
    private static final Deque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean lastL, lastR;

    public static void poll(Minecraft mc) {
        long w = mc.getWindow().handle();
        boolean l = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (l && !lastL) left.add(now);
        if (r && !lastR) right.add(now);
        lastL = l; lastR = r;
        prune(left, now); prune(right, now);
    }

    private static void prune(Deque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    public static int left() { return left.size(); }
    public static int right() { return right.size(); }
}

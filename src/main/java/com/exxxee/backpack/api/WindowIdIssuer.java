package com.exxxee.backpack.api;

public interface WindowIdIssuer {
    /** 窗口 id 号段大小，同时也是单个玩家可同时打开的窗口数上限。 */
    int MAX_OPEN_WINDOWS = 100;

    /** 号段已满、无法再分配窗口 id 时的返回值。 */
    int NO_WINDOW_ID = -1;

    /**
     * 分配一个当前未被占用的窗口 id。号段已满时返回 {@link #NO_WINDOW_ID}。
     * 窗口关闭后其 id 会释放，可被后续分配复用。
     */
    int nextWindowId();
}

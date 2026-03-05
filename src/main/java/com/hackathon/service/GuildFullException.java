package com.hackathon.service;

/**
 * ギルドの定員に達しているため参加できない場合にスローする例外。
 */
public class GuildFullException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 定員数 */
    private final int capacity;

    /**
     * 定員を指定して例外を生成する。
     *
     * @param capacity ギルドの定員数
     */
    public GuildFullException(int capacity) {
        super("ギルドの定員（" + capacity + "人）に達しています");
        this.capacity = capacity;
    }

    /**
     * 定員数を返す。
     *
     * @return 定員数
     */
    public int getCapacity() {
        return capacity;
    }
}

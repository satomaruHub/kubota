package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link LearningRecordForm} の単体テスト。
 */
class LearningRecordFormTest {

    @Test
    void getterAndSetter() {
        LearningRecordForm form = new LearningRecordForm();
        form.setMinutes(30);
        form.setMemo("メモ内容");
        assertThat(form.getMinutes()).isEqualTo(30);
        assertThat(form.getMemo()).isEqualTo("メモ内容");
    }

    @Test
    void equals_andHashCode() {
        LearningRecordForm a = new LearningRecordForm();
        a.setMinutes(10);
        a.setMemo("memo");
        LearningRecordForm b = new LearningRecordForm();
        b.setMinutes(10);
        b.setMemo("memo");
        LearningRecordForm c = new LearningRecordForm();
        c.setMinutes(20);
        c.setMemo("other");

        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void toString_containsFields() {
        LearningRecordForm form = new LearningRecordForm();
        form.setMinutes(15);
        form.setMemo("test");
        String s = form.toString();
        assertThat(s).contains("15").contains("test");
    }
}

package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link GuildForm} の単体テスト。
 */
class GuildFormTest {

    @Test
    void getterAndSetter() {
        GuildForm form = new GuildForm();
        form.setName("My Guild");
        form.setDescription("説明文");
        assertThat(form.getName()).isEqualTo("My Guild");
        assertThat(form.getDescription()).isEqualTo("説明文");
    }

    @Test
    void equals_andHashCode() {
        GuildForm a = new GuildForm();
        a.setName("G1");
        a.setDescription("d1");
        GuildForm b = new GuildForm();
        b.setName("G1");
        b.setDescription("d1");
        GuildForm c = new GuildForm();
        c.setName("G2");
        c.setDescription("d2");

        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void toString_containsFields() {
        GuildForm form = new GuildForm();
        form.setName("Guild");
        form.setDescription("Desc");
        String s = form.toString();
        assertThat(s).contains("Guild").contains("Desc");
    }
}

package com.loohp.interactivechat.registry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistrySanitizationTest {

    private static final String PLAYER_UUID = "8030b484-93cb-3e44-a5c9-97b5258ad3b1";

    @ParameterizedTest
    @ValueSource(strings = {
            "<chat=8030b484-93cb-3e44-a5c9-97b5258ad3b1:[inv]:>",
            "<chat=8030b484-93cb-3e44-a5c9-97b5258ad3b1:[inv]/[ender]/[pos]/[bal]/[ping]:>",
            "<chat=8030b484-93cb-3e44-a5c9-97b5258ad3b1:[inv]>",
            "<cmd=8030b484-93cb-3e44-a5c9-97b5258ad3b1:hello:>"
    })
    void removesCompleteOrMalformedSenderTags(String forgedTag) {
        assertEquals("hello  world", Registry.sanitizeSenderTags("hello " + forgedTag + " world"));
    }

    @Test
    void removesUnterminatedSenderTagAtEndOfInput() {
        assertEquals("hello ", Registry.sanitizeSenderTags("hello <chat=" + PLAYER_UUID + ":[inv]:"));
    }

    @Test
    void leavesNormalChatAndMentionTagsAlone() {
        assertEquals("hello @Player <chat=hello>", Registry.sanitizeSenderTags("hello @Player <chat=hello>"));
    }

}

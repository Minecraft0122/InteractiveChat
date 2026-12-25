package com.loohp.interactivechat.listeners;

import com.loohp.interactivechat.InteractiveChat;
import com.loohp.interactivechat.objectholders.SignedMessageModificationData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProxySenderTagTrustTest {

    private static final UUID ATTACKER = UUID.fromString("93a7e1d4-0c7d-4d03-8e12-15e901b7b100");
    private static final UUID VICTIM = UUID.fromString("8030b484-93cb-3e44-a5c9-97b5258ad3b1");

    @BeforeEach
    void setUp() {
        InteractiveChat.bungeecordMode = true;
        InteractiveChat.signedMessageModificationData.clear();
    }

    @AfterEach
    void tearDown() {
        InteractiveChat.signedMessageModificationData.clear();
    }

    @Test
    void forgedSenderTagIsRemovedEvenInProxyMode() {
        String forged = "<chat=" + VICTIM + ":[inv]/[ender]:>";

        assertEquals("", ChatEvents.checkSignedModificationsFromProxy(ATTACKER, forged));
    }

    @Test
    void announcedSignedModificationCanReplaceTheOriginalOnce() {
        String original = "<chat=" + VICTIM + ":[inv]:>";
        String modified = "[victim's inventory]";
        announce(original, modified);

        assertEquals(modified, ChatEvents.checkSignedModificationsFromProxy(ATTACKER, original));
        assertEquals("", ChatEvents.checkSignedModificationsFromProxy(ATTACKER, original));
    }

    @Test
    void announcedUnsignedModificationMatchesForwardedMessage() {
        String original = "<chat=" + VICTIM + ":[inv]:>";
        String modified = "<chat=" + ATTACKER + ":[inv]:>";
        announce(original, modified);

        assertEquals(modified, ChatEvents.checkSignedModificationsFromProxy(ATTACKER, modified));
    }

    @Test
    void announcedModificationCannotSmuggleAnotherPlayersTag() {
        String modified = "hello <chat=" + VICTIM + ":[inv]:> world";
        announce("hello world", modified);

        assertEquals("hello  world", ChatEvents.checkSignedModificationsFromProxy(ATTACKER, modified));
    }

    private static void announce(String original, String modified) {
        SignedMessageModificationData data = new SignedMessageModificationData(ATTACKER, System.currentTimeMillis(), original, modified);
        InteractiveChat.signedMessageModificationData.put(ATTACKER, Collections.synchronizedList(new LinkedList<>(Collections.singletonList(data))));
    }

}

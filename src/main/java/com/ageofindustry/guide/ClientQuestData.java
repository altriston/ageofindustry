package com.ageofindustry.guide;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Client-side copy of the local player's completed quests (synced by QuestSyncPayload). */
public final class ClientQuestData {
    private static final Set<String> DONE = new HashSet<>();

    public static void set(Collection<String> done) {
        DONE.clear();
        DONE.addAll(done);
    }

    public static boolean has(String questId) {
        return DONE.contains(questId);
    }

    public static int count(GuideContent.Chapter chapter) {
        int n = 0;
        for (GuideContent.Entry en : chapter.entries()) if (en.isQuest() && DONE.contains(en.id())) n++;
        return n;
    }

    public static int total(GuideContent.Chapter chapter) {
        int n = 0;
        for (GuideContent.Entry en : chapter.entries()) if (en.isQuest()) n++;
        return n;
    }

    private ClientQuestData() {}
}

package id.digidaw.menu.client;

/** Latest server-authoritative statistics for the local player. */
public final class ProfileStatsData {
    private static volatile ProfileStatsPayload latest;

    private ProfileStatsData() {}

    public static void update(ProfileStatsPayload payload) {
        latest = payload;
    }

    public static ProfileStatsPayload get() {
        return latest;
    }

    public static boolean isAvailable() {
        return latest != null;
    }

    public static void clear() {
        latest = null;
    }
}

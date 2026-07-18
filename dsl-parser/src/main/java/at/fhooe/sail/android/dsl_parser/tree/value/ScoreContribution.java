package at.fhooe.sail.android.dsl_parser.tree.value;

public class ScoreContribution {

    public static final String KIND_BASE = "BASE";
    public static final String KIND_ANCHOR = "ANCHOR";
    public static final String KIND_DIVERSITY = "DIVERSITY";
    public static final String KIND_SPRAWL = "SPRAWL";

    public final String kind;
    public final String label;
    public final int points;

    public ScoreContribution(String kind, String label, int points) {
        this.kind = kind;
        this.label = label;
        this.points = points;
    }
}

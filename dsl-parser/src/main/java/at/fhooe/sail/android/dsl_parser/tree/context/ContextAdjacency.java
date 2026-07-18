package at.fhooe.sail.android.dsl_parser.tree.context;

public class ContextAdjacency extends ContextObject {
    public final int sameCount;
    public final int differentCount;

    public ContextAdjacency(int sameCount, int differentCount) {
        this.sameCount = sameCount;
        this.differentCount = differentCount;
    }
}

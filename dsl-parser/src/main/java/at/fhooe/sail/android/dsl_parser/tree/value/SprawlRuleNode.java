package at.fhooe.sail.android.dsl_parser.tree.value;

import at.fhooe.sail.android.dsl_parser.tree.TreeNode;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextAdjacency;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType;
import at.fhooe.sail.android.dsl_parser.tree.exception.NodeError;

public class SprawlRuleNode extends TreeNode {

    private final String zoneType;
    private final int threshold;
    private final int pointsPerExcessNeighbour;

    private String boundZone = null;
    private ContextAdjacency adjacency = null;

    public SprawlRuleNode(String zoneType, int threshold, int pointsPerExcessNeighbour) {
        this.zoneType = zoneType;
        this.threshold = threshold;
        this.pointsPerExcessNeighbour = pointsPerExcessNeighbour;
    }

    @Override
    public Object calculate() throws NodeError {
        int sameCount = adjacency != null ? adjacency.sameCount : 0;
        int excess = Math.max(0, sameCount - threshold);
        boolean matches = boundZone != null && boundZone.equals(zoneType) && excess > 0;
        int awarded = matches ? pointsPerExcessNeighbour * excess : 0;
        String label = "Sprawl x" + excess;
        return new ScoreContribution(ScoreContribution.KIND_SPRAWL, label, awarded);
    }

    @Override
    public void setVariableParameters(ContextObject[] context) {
        if (context == null) return;
        for (ContextObject object : context) {
            if (object instanceof ContextZoneType) {
                boundZone = (String) object.value;
            } else if (object instanceof ContextAdjacency) {
                adjacency = (ContextAdjacency) object;
            }
        }
    }

    @Override
    public void clear() {
        boundZone = null;
        adjacency = null;
    }
}

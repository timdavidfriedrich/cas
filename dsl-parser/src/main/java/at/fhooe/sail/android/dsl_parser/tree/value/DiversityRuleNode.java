package at.fhooe.sail.android.dsl_parser.tree.value;

import at.fhooe.sail.android.dsl_parser.tree.TreeNode;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextAdjacency;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType;
import at.fhooe.sail.android.dsl_parser.tree.exception.NodeError;

public class DiversityRuleNode extends TreeNode {

    private final String zoneType;
    private final int pointsPerNeighbour;

    private String boundZone = null;
    private ContextAdjacency adjacency = null;

    public DiversityRuleNode(String zoneType, int pointsPerNeighbour) {
        this.zoneType = zoneType;
        this.pointsPerNeighbour = pointsPerNeighbour;
    }

    @Override
    public Object calculate() throws NodeError {
        int differentCount = adjacency != null ? adjacency.differentCount : 0;
        boolean matches = boundZone != null && boundZone.equals(zoneType) && differentCount > 0;
        int awarded = matches ? pointsPerNeighbour * differentCount : 0;
        String label = "Diverse neighbours x" + differentCount;
        return new ScoreContribution(ScoreContribution.KIND_DIVERSITY, label, awarded);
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

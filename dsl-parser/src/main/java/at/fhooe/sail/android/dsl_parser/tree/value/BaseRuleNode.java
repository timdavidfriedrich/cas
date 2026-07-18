package at.fhooe.sail.android.dsl_parser.tree.value;

import at.fhooe.sail.android.dsl_parser.tree.TreeNode;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType;
import at.fhooe.sail.android.dsl_parser.tree.exception.NodeError;

public class BaseRuleNode extends TreeNode {

    private final String zoneType;
    private final int points;

    private String boundZone = null;

    public BaseRuleNode(String zoneType, int points) {
        this.zoneType = zoneType;
        this.points = points;
    }

    @Override
    public Object calculate() throws NodeError {
        int awarded = (boundZone != null && boundZone.equals(zoneType)) ? points : 0;
        return new ScoreContribution(ScoreContribution.KIND_BASE, "Base value", awarded);
    }

    @Override
    public void setVariableParameters(ContextObject[] context) {
        if (context == null) return;
        for (ContextObject object : context) {
            if (object instanceof ContextZoneType) {
                boundZone = (String) object.value;
            }
        }
    }

    @Override
    public void clear() {
        boundZone = null;
    }
}

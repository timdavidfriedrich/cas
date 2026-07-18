package at.fhooe.sail.android.dsl_parser.tree.value;

import at.fhooe.sail.android.dsl_parser.tree.TreeNode;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextContainedCategories;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType;
import at.fhooe.sail.android.dsl_parser.tree.exception.NodeError;

import java.util.Set;

public class ContainsRuleNode extends TreeNode {

    private final String zoneType;
    private final String poiCategory;
    private final int points;

    private String boundZone = null;
    private Set<String> containedCategories = null;

    public ContainsRuleNode(String zoneType, String poiCategory, int points) {
        this.zoneType = zoneType;
        this.poiCategory = poiCategory;
        this.points = points;
    }

    @Override
    public Object calculate() throws NodeError {
        boolean matches = boundZone != null
                && boundZone.equals(zoneType)
                && containedCategories != null
                && containedCategories.contains(poiCategory);
        int awarded = matches ? points : 0;
        return new ScoreContribution(ScoreContribution.KIND_ANCHOR, poiCategory, awarded);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setVariableParameters(ContextObject[] context) {
        if (context == null) return;
        for (ContextObject object : context) {
            if (object instanceof ContextZoneType) {
                boundZone = (String) object.value;
            } else if (object instanceof ContextContainedCategories) {
                containedCategories = (Set<String>) object.value;
            }
        }
    }

    @Override
    public void clear() {
        boundZone = null;
        containedCategories = null;
    }
}

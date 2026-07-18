package at.fhooe.sail.android.dsl_parser.tree.value;

import at.fhooe.sail.android.dsl_parser.tree.TreeNode;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextNearbyCategories;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType;
import at.fhooe.sail.android.dsl_parser.tree.exception.NodeError;

import java.util.Set;


public class ValueRuleNode extends TreeNode {

    private final String zoneType;
    private final String poiCategory;
    private final int delta;

    private String boundZone = null;
    private Set<String> nearby = null;

    public ValueRuleNode(String zoneType, String poiCategory, int delta) {
        this.zoneType = zoneType;
        this.poiCategory = poiCategory;
        this.delta = delta;
    }

    @Override
    public Object calculate() throws NodeError {
        if (boundZone != null
                && boundZone.equals(zoneType)
                && nearby != null
                && nearby.contains(poiCategory)) {
            return delta;
        }
        return 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setVariableParameters(ContextObject[] _context) {
        if (_context == null) return;
        for (ContextObject o : _context) {
            if (o instanceof ContextZoneType) {
                boundZone = (String) o.value;
            } else if (o instanceof ContextNearbyCategories) {
                nearby = (Set<String>) o.value;
            }
        }
    }

    @Override
    public void clear() {
        boundZone = null;
        nearby = null;
    }
}

package at.fhooe.sail.android.dsl_parser.tree.command;

import at.fhooe.sail.android.dsl_parser.tree.TreeNode;
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject;
import at.fhooe.sail.android.dsl_parser.tree.exception.NodeError;

import java.util.List;

public class ZoneCommandNode extends TreeNode {

    private final String zoneType;
    private final List<String> cells;

    public ZoneCommandNode(String zoneType, List<String> cells) {
        this.zoneType = zoneType;
        this.cells = cells;
    }

    @Override
    public Object calculate() throws NodeError {
        if (zoneType == null || cells == null || cells.isEmpty()) throw new NodeError();
        return new ZoneCommand(zoneType, cells);
    }

    @Override
    public void setVariableParameters(ContextObject[] _context) { }

    @Override
    public void clear() { }
}

package graphify.schema

public enum class NodeType(
    public val wire: String,
) {
    PROJECT("project"),
    DIRECTORY("directory"),
    FILE("file"),
    SECTION("section"),
}

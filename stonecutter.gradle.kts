// The Stonecutter project controller (runs once, singleton). The active
// version decides the state of the versioned comments in the shared src/ -
// file-based so the IDE and ad-hoc builds can switch without editing this
// file. CI builds each node's generated sources explicitly.
plugins {
    id("dev.kikugie.stonecutter")
    // Pre-register the loader toolkits on the build classpath (apply false) so
    // the per-node scripts can apply them by id without a version. Only
    // ModDevGradle is used today; LegacyForge (forge <= 1.20.1) and Loom
    // (fabric) join when this repo grows those targets.
    id("net.neoforged.moddev") version "2.0.148" apply false
    id("fabric-loom") version "1.13-SNAPSHOT" apply false
}

stonecutter active file(".sc_active_version")

stonecutter parameters {
    // Boolean constants from the node's loader suffix, for the versioned
    // comments in src/ (e.g. //? if neoforge { ... //?}).
    constants.match(current.project.substringAfterLast('-'), "neoforge", "forge", "fabric")
}

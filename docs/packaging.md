# Packaging

## Windows (jpackage)

Build the jar:

```bash
mvn -DskipTests package
```

Create a runtime image (optional):

```bash
jlink --no-header-files --no-man-pages --strip-debug --compress=2 \
  --add-modules java.base,java.desktop,java.logging,java.management,java.naming,java.security.jgss \
  --output target/runtime
```

Create the installer bundle with runtime included:

```bash
jpackage --name MonitoringAgent --input target --main-jar monitoring-0.0.1-SNAPSHOT.jar \
  --type msi --win-dir-chooser --win-menu --win-shortcut \
  --runtime-image target/runtime
```

## Linux (runtime bundle + systemd)

```bash
mvn -DskipTests package
jlink --no-header-files --no-man-pages --strip-debug --compress=2 \
  --add-modules java.base,java.desktop,java.logging,java.management,java.naming,java.security.jgss \
  --output ./runtime
```

Copy `runtime/` and `target/monitoring-0.0.1-SNAPSHOT.jar` into `/opt/agent`.
Create a small launch script `/opt/agent/bin/agent` and register the unit from
`docs/systemd/agent.service`.

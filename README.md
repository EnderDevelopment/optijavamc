# OptiJavaMC - Minecraft Server Performance Plugin

OptiJavaMC is a lightweight server-side Minecraft performance plugin (PerfMod) for Paper 1.21 servers. It helps fight lag by providing a live TPS/MSPT monitor with admin alerts, a configurable per-chunk entity limiter that removes excess mobs, a chunk garbage collector that unloads idle chunks to free memory, and a single `/perf` command to inspect and tune everything at runtime without restarting the server.

## Install

1. Build the plugin with Maven (Java 21 required):

   ```
   mvn clean package
   ```

2. Copy the resulting `target/plugin.jar` into your server's `plugins` folder.
3. Start the server. A default `config.yml` is created automatically on first run.
4. Restart or reload the server if you changed the config before the first start.

## Use

- `/perf lag` - show current TPS (1m/5m/15m), average MSPT, loaded chunk count and total entity count.
- `/perf entities` - run the entity limiter immediately; removes living entities above the configured per-chunk caps (fresh spawns younger than 600 ticks are ignored, `-1` caps are unlimited).
- `/perf chunks` - run the chunk GC immediately; unloads idle chunks with no players nearby so Paper can reclaim memory.
- `/perf reload` - reload `config.yml` without restarting the server.

Configuration keys in `config.yml`:

- `entity-limiter.default-cap` - default maximum living entities per type per chunk (default 60).
- `entity-limiter.caps` - per-entity-type caps (e.g. `ZOMBIE: 40`, `CREEPER: 20`).
- `chunk-gc.idle-minutes` - idle chunk unload interval in minutes; set `0` to disable.
- `monitor.tps-threshold` - admins are alerted when 1-minute TPS drops below this value (default 15.0).

All commands require the `perfmod.admin` permission (granted to server operators by default). Command tab completion is supported.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/2abefcf7-1d09-4346-8008-4039c87edf04?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=2abefcf7-1d09-4346-8008-4039c87edf04

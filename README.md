<p align="center">
  <img src="src/main/resources/logo.png" width="200" alt="Create: Fluid Conservation">
</p>

<h1 align="center">Create: Fluid Conservation</h1>

<p align="center"><i>Every millibucket accounted for.</i></p>

<p align="center">
  <a href="https://modrinth.com/mod/create-fluid-conservation">Modrinth</a>
</p>

Create: Fluid Conservation is a lightweight Create addon that improves fluid conservation and introduces more meaningful fluid infrastructure, particularly in environments with finite water sources.

## Finite Steam Boilers

In standard Create, steam boilers operate based on incoming water throughput rather than physically stored water. Incoming water is consumed regardless of the boiler's actual requirements.

Fluid Conservation replaces this behaviour with a physical water reservoir.

### Features

- **Physical reservoirs** — Boilers retain their fluid inventory and only accept as much fluid as they can store.
- **Actual water consumption** — Operating boilers consume water according to their effective power level rather than incoming water throughput.
- **Hydraulic reserves** — Excess incoming water accumulates inside the boiler, allowing continued operation during interruptions to its water supply.
- **Natural equilibrium** — When water delivery is insufficient to sustain full power, boilers automatically reduce their operating level and consumption until supply and demand balance.
- **Stable operation** — Reservoir-based hysteresis prevents rapid power fluctuations from destabilizing kinetic networks.
- **Bucket priming** — Bootstrap a self-feeding boiler with a single bucket of water, without requiring a separate primer pump.
- **Steam whistle consumption** — Steam whistles require and consume water independently of steam engines, drawing from the same reservoir.
- **Accessible reservoirs** — Fluids can be inserted into and extracted from formed boilers using pipes or buckets, allowing unused water to be recovered.
- **Native tooltips** — Engineer's goggles display the boiler's actual fluid contents and storage capacity alongside Create's existing boiler statistics.

All of this is achieved without introducing any new blocks, items, machines or recipes.

## How It Works

A boiler's operating level is constrained by three factors:

- Structural capacity
- Available heat
- Stored water

Each full bucket of stored water unlocks one water level, up to a maximum of eighteen levels.

Once a level is reached, the boiler can continue operating at that level until its water reserves fall sufficiently below the activation threshold. This asymmetric hysteresis provides a 1,500 mB deadband between upward and downward transitions for levels two through eighteen, helping boilers remain stable through temporary interruptions in water delivery and kinetic network updates.

The boiler must always have enough water to sustain its current tick of operation.

By default, boilers consume 10 mB of water per tick per operating level, limited by the number of attached steam engines. Steam whistles independently consume 1 mB per tick while blowing.

This creates a naturally self-regulating system:

- **Supply exceeds consumption:** The reservoir fills, allowing the boiler to increase its operating level. Once maximum power is reached, surplus water accumulates until the reservoir is full, at which point the boiler stops accepting excess water.
- **Supply matches consumption:** The boiler maintains its operating level and water reserves.
- **Supply falls below consumption:** The reservoir drains, gradually reducing the boiler's operating level and water consumption until equilibrium is reached. Intermediate supply rates may result in occasional transitions between adjacent levels.
- **Supply stops:** The boiler continues operating on its stored reserves until it runs out of usable water.

Water delivery is no longer simply a prerequisite for generating power. It is a physical resource that can be accumulated, consumed, recovered and managed.

## Configuration

### Server

| Option | Default | Description |
|---|---|---|
| `finiteWaterReservoir` | `true` | Enables physical boiler reservoirs and finite water consumption. |
| `engineWaterConsumption` | `10` | Water consumption in mB/t per operating level, subject to the consumption mode. |
| `steamConsumptionMode` | `COUNT` | `LEVEL` consumes water according to the operating boiler level. `COUNT` limits consumption to the number of attached steam engines. |
| `whistleWaterConsumption` | `1` | Water consumption in mB/t per active steam whistle. Set to zero to disable whistle consumption. |

Disabling finite reservoirs restores Create's original throughput-based boiler mechanics while retaining the configurable water requirement.

### Client

| Option | Default | Description |
|---|---|---|
| `showBoilerReservoir` | `true` | Displays boiler reservoir contents in engineer's goggles. |
| `showBoilerConsumption` | `true` | Displays the boiler's current engine water consumption. |
| `showExtractableCapacity` | `true` | Displays the currently extractable stress capacity of the attached steam engines. |

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.125 and higher
- Create 6.0.x

Install on both the client and server for multiplayer.

No additional fluid physics mods are required.

## License

The source code of Create: Fluid Conservation is licensed under the
[MIT License](LICENSE).

Third-party artwork remains subject to its respective rights and licenses.

<details>
<summary>Artwork Credits</summary>

- *Portrait of Antoine Laurent Lavoisier and His Wife*, by Jacques-Louis David (1788), sourced from the [Metropolitan Museum of Art](https://www.metmuseum.org/art/collection/search/436106) (public domain).
- Create wrench and addon logo background, sourced from the [Create Addon Mods wiki page](https://create.fandom.com/wiki/Create_Addon_Mods).

Logo composition by Nemirel345.

</details>

<details>
<summary>Template License</summary>

The original NeoForge MDK template is separately licensed under the MIT License.
See [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).

</details>
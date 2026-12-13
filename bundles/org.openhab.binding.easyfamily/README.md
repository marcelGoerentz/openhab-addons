# EasyFamily Binding

The EasyFamily binding connects Eaton easyE4 controllers to openHAB over the controller's HTTP/HTTPS API.
It reads controller state and I/O values, exposes marker operands, and can write program state and marker values.

## Supported Things

| Thing type | Description |
|---|---|
| `easyE4` | Eaton easyE4 programmable logic controller |

## Discovery

The binding broadcasts a UDP discovery request on port `11111` across available IPv4 interfaces.
The controller must be reachable on the same local network and have its web server enabled for HTTP/HTTPS access.

## Thing Configuration

| Parameter | Type | Required | Default | Description |
|---|---|---:|---|---|
| `ipAddress` | text | yes | - | Controller IP address or resolvable host name |
| `encryption` | boolean | yes | `false` | Use HTTPS |
| `port` | integer | yes | `80` | Web server port; use `443` for HTTPS unless configured otherwise |
| `apiKey` | text | yes | - | API bearer key from the controller |
| `connectionTimeOut` | integer | no | `5000` | HTTP connection timeout in milliseconds |
| `pollingInterval` | integer | no | `1000` | Polling interval in milliseconds |
| `loadCommentaryList` | boolean | yes | `true` | Create channels from the controller's operand commentary |

The API key must be at least 80 characters.

## Channels

`programState` reports whether the controller program is running and accepts `ON`/`OFF` commands to run or stop it.
`ioxState` indicates the external I/O bus state.

When commentary loading is enabled, the binding creates channels for operands described by the controller.
The channel identifier uses the operand address, for example `I01`, `Q01`, `M01`, `MB03`, or `MD01`.
Channels with a network prefix use the network identifier before the operand code, for example `1ND04`.
Only primary controller operand addresses are exposed; function-block-specific commentary addresses are skipped.

| Operand family | Item type | Access |
|---|---|---|
| Inputs (`I`) and outputs (`Q`) | Switch | read-only |
| Analog inputs (`IA`) and outputs (`IQ`) | Number | read-only |
| Markers (`M`, `MB`, `MW`, `MD`) | Switch or Number | read/write |
| Network markers (`N`, `NB`, `NW`, `ND`) | Switch or Number | read/write |

## Example

```java
Thing easyfamily:easyE4:controller "easyE4" [
    ipAddress="192.168.1.20",
    encryption=false,
    port=80,
    apiKey="<controller API key>",
    pollingInterval=1000,
    loadCommentaryList=true
]
```

```java
Switch ControllerRunning "Controller running" {
    channel="easyfamily:easyE4:controller:programState"
}
Switch PumpOutput "Pump output" {
    channel="easyfamily:easyE4:controller:Q01"
}
Number Temperature "Temperature" {
    channel="easyfamily:easyE4:controller:IA01"
}
```

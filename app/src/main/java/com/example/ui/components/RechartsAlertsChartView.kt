package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.DailyAlertStat
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import org.json.JSONArray
import org.json.JSONObject

class RechartsJavascriptBridge(
    private val onDaySelected: ((DailyAlertStat) -> Unit)?
) {
    @JavascriptInterface
    fun onSelectDay(
        dateLabel: String,
        isoDate: String,
        timestamp: Long,
        total: Int,
        overspeed: Int,
        sudden: Int,
        turn: Int,
        emergency: Int
    ) {
        val stat = DailyAlertStat(
            dateLabel = dateLabel,
            isoDate = isoDate,
            timestamp = timestamp,
            overspeedCount = overspeed,
            suddenMovementCount = sudden,
            turnAlertCount = turn,
            emergencyCount = emergency
        )
        onDaySelected?.invoke(stat)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RechartsAlertsChartView(
    stats: List<DailyAlertStat>,
    modifier: Modifier = Modifier,
    chartStyle: String = "BAR", // "BAR", "AREA", "PIE"
    filterType: String = "ALL", // "ALL", "OVERSPEED", "SUDDEN_MOVEMENT", "UPCOMING_TURN", "EMERGENCY"
    onDaySelected: ((DailyAlertStat) -> Unit)? = null
) {
    val context = LocalContext.current
    var isWebViewReady by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Convert list of 30-day stats into compact JSON array for Recharts
    val statsJson = remember(stats) {
        val jsonArray = JSONArray()
        for (item in stats) {
            val obj = JSONObject()
            obj.put("date", item.dateLabel)
            obj.put("iso", item.isoDate)
            obj.put("timestamp", item.timestamp)
            obj.put("overspeed", item.overspeedCount)
            obj.put("sudden", item.suddenMovementCount)
            obj.put("turn", item.turnAlertCount)
            obj.put("emergency", item.emergencyCount)
            obj.put("total", item.totalAlerts)
            jsonArray.put(obj)
        }
        jsonArray.toString()
    }

    // Push new data and render configuration to the Recharts WebView when state updates
    LaunchedEffect(statsJson, chartStyle, filterType, isWebViewReady) {
        if (isWebViewReady && webViewRef != null) {
            val escapedJson = statsJson.replace("\\", "\\\\").replace("'", "\\'")
            val js = "if (window.updateRecharts) { window.updateRecharts('$escapedJson', '$chartStyle', '$filterType'); }"
            webViewRef?.evaluateJavascript(js, null)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NavyBackground)
            .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
            .testTag("recharts_webview_container"),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    // Disable hardware acceleration to prevent mesa rendernode glitches
                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                    setBackgroundColor(0xFF0A1128.toInt())

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        allowContentAccess = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    }

                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isWebViewReady = true
                            val escapedJson = statsJson.replace("\\", "\\\\").replace("'", "\\'")
                            view?.evaluateJavascript(
                                "if (window.updateRecharts) { window.updateRecharts('$escapedJson', '$chartStyle', '$filterType'); }",
                                null
                            )
                        }
                    }

                    addJavascriptInterface(
                        RechartsJavascriptBridge(onDaySelected),
                        "AndroidRechartsBridge"
                    )

                    val html = buildRechartsHtml(statsJson, chartStyle, filterType)
                    loadDataWithBaseURL("https://cdn.jsdelivr.net", html, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            },
            update = { wv ->
                webViewRef = wv
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!isWebViewReady) {
            CircularProgressIndicator(
                color = ElectricCyan,
                strokeWidth = 2.5.dp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }
}

private fun buildRechartsHtml(initialDataJson: String, initialStyle: String, initialFilter: String): String {
    return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
  <title>SmartDrive Recharts Safety Alerts</title>
  <style>
    * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
    html, body {
      margin: 0;
      padding: 0;
      width: 100%;
      height: 100%;
      background-color: #0A1128;
      color: #FFFFFF;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
      overflow: hidden;
      user-select: none;
    }
    #chart-container {
      width: 100%;
      height: 100%;
      position: relative;
      padding: 6px;
      display: flex;
      flex-direction: column;
    }
    #recharts-root {
      width: 100%;
      height: 100%;
      flex: 1;
    }
    .custom-tooltip {
      background: rgba(16, 26, 56, 0.95);
      border: 1px solid #00E5FF;
      border-radius: 10px;
      padding: 10px 14px;
      box-shadow: 0 4px 20px rgba(0, 229, 255, 0.25);
      backdrop-filter: blur(8px);
      min-width: 150px;
      font-size: 12px;
    }
    .tooltip-date {
      font-weight: 700;
      color: #FFFFFF;
      font-size: 13px;
      margin-bottom: 6px;
      border-bottom: 1px solid #1E2D5A;
      padding-bottom: 4px;
    }
    .tooltip-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin: 4px 0;
      font-size: 11px;
    }
    .tooltip-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      display: inline-block;
      margin-right: 6px;
    }
    .tooltip-total {
      margin-top: 6px;
      padding-top: 4px;
      border-top: 1px dashed #1E2D5A;
      font-weight: 700;
      color: #00E5FF;
      display: flex;
      justify-content: space-between;
    }
    #fallback-container {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
    }
    .recharts-default-legend {
      margin-bottom: 4px !important;
      font-size: 11px !important;
    }
    .recharts-legend-item-text {
      color: #8E9BB4 !important;
      font-size: 11px !important;
    }
  </style>

  <!-- React 18, ReactDOM 18, and Recharts Standalone UMD -->
  <script src="https://cdn.jsdelivr.net/npm/react@18.2.0/umd/react.production.min.js"></script>
  <script src="https://cdn.jsdelivr.net/npm/react-dom@18.2.0/umd/react-dom.production.min.js"></script>
  <script src="https://cdn.jsdelivr.net/npm/recharts/umd/Recharts.min.js"></script>
</head>
<body>
  <div id="chart-container">
    <div id="recharts-root"></div>
  </div>

  <script>
    (function() {
      let rawData = [];
      let currentStyle = "$initialStyle";
      let currentFilter = "$initialFilter";
      let isRechartsReady = false;

      try {
        rawData = JSON.parse('$initialDataJson');
      } catch (err) {
        rawData = [];
      }

      function filterDataset(data, filter) {
        if (!data || !data.length) return [];
        return data.map(item => {
          const itemCopy = Object.assign({}, item);
          if (filter === 'OVERSPEED') {
            itemCopy.sudden = 0;
            itemCopy.turn = 0;
            itemCopy.emergency = 0;
            itemCopy.total = item.overspeed;
          } else if (filter === 'SUDDEN_MOVEMENT') {
            itemCopy.overspeed = 0;
            itemCopy.turn = 0;
            itemCopy.emergency = 0;
            itemCopy.total = item.sudden;
          } else if (filter === 'UPCOMING_TURN') {
            itemCopy.overspeed = 0;
            itemCopy.sudden = 0;
            itemCopy.emergency = 0;
            itemCopy.total = item.turn;
          } else if (filter === 'EMERGENCY') {
            itemCopy.overspeed = 0;
            itemCopy.sudden = 0;
            itemCopy.turn = 0;
            itemCopy.total = item.emergency;
          }
          return itemCopy;
        });
      }

      function handleBarClick(entry) {
        if (entry && entry.payload) {
          const p = entry.payload;
          if (window.AndroidRechartsBridge) {
            window.AndroidRechartsBridge.onSelectDay(
              p.date || "",
              p.iso || "",
              p.timestamp || 0,
              p.total || 0,
              p.overspeed || 0,
              p.sudden || 0,
              p.turn || 0,
              p.emergency || 0
            );
          }
        }
      }

      // Custom Recharts Dark Neon Tooltip Component
      function CustomTooltip(props) {
        const { active, payload, label } = props;
        if (!active || !payload || !payload.length) return null;
        const data = payload[0].payload;
        return React.createElement('div', { className: 'custom-tooltip' },
          React.createElement('div', { className: 'tooltip-date' }, (data && data.date) ? data.date : label),
          React.createElement('div', { className: 'tooltip-row', style: { color: '#FF1744' } },
            React.createElement('span', null,
              React.createElement('span', { className: 'tooltip-dot', style: { background: '#FF1744' } }),
              'Overspeed:'
            ),
            React.createElement('strong', null, data.overspeed || 0)
          ),
          React.createElement('div', { className: 'tooltip-row', style: { color: '#FFB300' } },
            React.createElement('span', null,
              React.createElement('span', { className: 'tooltip-dot', style: { background: '#FFB300' } }),
              'Sudden Movement:'
            ),
            React.createElement('strong', null, data.sudden || 0)
          ),
          React.createElement('div', { className: 'tooltip-row', style: { color: '#00E5FF' } },
            React.createElement('span', null,
              React.createElement('span', { className: 'tooltip-dot', style: { background: '#00E5FF' } }),
              'Upcoming Turn:'
            ),
            React.createElement('strong', null, data.turn || 0)
          ),
          React.createElement('div', { className: 'tooltip-row', style: { color: '#E040FB' } },
            React.createElement('span', null,
              React.createElement('span', { className: 'tooltip-dot', style: { background: '#E040FB' } }),
              'Emergency SOS:'
            ),
            React.createElement('strong', null, data.emergency || 0)
          ),
          React.createElement('div', { className: 'tooltip-total' },
            React.createElement('span', null, 'Total Alerts:'),
            React.createElement('span', null, data.total || 0)
          )
        );
      }

      function renderRechartsComponent(data, style, filter) {
        if (!window.Recharts || !window.React || !window.ReactDOM) {
          renderFallbackSvg(data, filter);
          return;
        }

        const R = window.Recharts;
        const e = React.createElement;
        const filteredData = filterDataset(data, filter);

        let chartElement = null;

        if (style === 'AREA') {
          // Recharts Stacked Area Chart
          chartElement = e(R.ResponsiveContainer, { width: '100%', height: '100%' },
            e(R.AreaChart, { data: filteredData, margin: { top: 12, right: 12, left: -20, bottom: 0 } },
              e('defs', null,
                e('linearGradient', { id: 'gradOverspeed', x1: '0', y1: '0', x2: '0', y2: '1' },
                  e('stop', { offset: '5%', stopColor: '#FF1744', stopOpacity: 0.8 }),
                  e('stop', { offset: '95%', stopColor: '#FF1744', stopOpacity: 0.05 })
                ),
                e('linearGradient', { id: 'gradSudden', x1: '0', y1: '0', x2: '0', y2: '1' },
                  e('stop', { offset: '5%', stopColor: '#FFB300', stopOpacity: 0.8 }),
                  e('stop', { offset: '95%', stopColor: '#FFB300', stopOpacity: 0.05 })
                ),
                e('linearGradient', { id: 'gradTurn', x1: '0', y1: '0', x2: '0', y2: '1' },
                  e('stop', { offset: '5%', stopColor: '#00E5FF', stopOpacity: 0.8 }),
                  e('stop', { offset: '95%', stopColor: '#00E5FF', stopOpacity: 0.05 })
                ),
                e('linearGradient', { id: 'gradEmergency', x1: '0', y1: '0', x2: '0', y2: '1' },
                  e('stop', { offset: '5%', stopColor: '#E040FB', stopOpacity: 0.8 }),
                  e('stop', { offset: '95%', stopColor: '#E040FB', stopOpacity: 0.05 })
                )
              ),
              e(R.CartesianGrid, { strokeDasharray: '3 3', stroke: '#1E2D5A' }),
              e(R.XAxis, {
                dataKey: 'date',
                stroke: '#8E9BB4',
                fontSize: 10,
                tickLine: false,
                interval: 4
              }),
              e(R.YAxis, {
                stroke: '#8E9BB4',
                fontSize: 10,
                tickLine: false,
                allowDecimals: false
              }),
              e(R.Tooltip, { content: e(CustomTooltip) }),
              e(R.Legend, { iconType: 'circle', wrapperStyle: { paddingTop: '8px' } }),
              e(R.Area, {
                type: 'monotone',
                dataKey: 'overspeed',
                name: 'Overspeed',
                stackId: '1',
                stroke: '#FF1744',
                fill: 'url(#gradOverspeed)'
              }),
              e(R.Area, {
                type: 'monotone',
                dataKey: 'sudden',
                name: 'Sudden Movement',
                stackId: '1',
                stroke: '#FFB300',
                fill: 'url(#gradSudden)'
              }),
              e(R.Area, {
                type: 'monotone',
                dataKey: 'turn',
                name: 'Upcoming Turn',
                stackId: '1',
                stroke: '#00E5FF',
                fill: 'url(#gradTurn)'
              }),
              e(R.Area, {
                type: 'monotone',
                dataKey: 'emergency',
                name: 'Emergency SOS',
                stackId: '1',
                stroke: '#E040FB',
                fill: 'url(#gradEmergency)'
              })
            )
          );
        } else if (style === 'PIE') {
          // Recharts Category Distribution Pie Chart
          const totalOver = filteredData.reduce((acc, c) => acc + (c.overspeed || 0), 0);
          const totalSud = filteredData.reduce((acc, c) => acc + (c.sudden || 0), 0);
          const totalTurn = filteredData.reduce((acc, c) => acc + (c.turn || 0), 0);
          const totalSos = filteredData.reduce((acc, c) => acc + (c.emergency || 0), 0);
          const grandTotal = totalOver + totalSud + totalTurn + totalSos;

          const pieData = [
            { name: 'Overspeed', value: totalOver, color: '#FF1744' },
            { name: 'Sudden Movement', value: totalSud, color: '#FFB300' },
            { name: 'Upcoming Turn', value: totalTurn, color: '#00E5FF' },
            { name: 'Emergency SOS', value: totalSos, color: '#E040FB' }
          ].filter(item => item.value > 0);

          chartElement = e(R.ResponsiveContainer, { width: '100%', height: '100%' },
            e(R.PieChart, null,
              e(R.Pie, {
                data: pieData,
                cx: '50%',
                cy: '50%',
                innerRadius: 55,
                outerRadius: 90,
                paddingAngle: 4,
                dataKey: 'value'
              },
                pieData.map((entry, index) =>
                  e(R.Cell, { key: 'cell-' + index, fill: entry.color, stroke: '#0A1128', strokeWidth: 2 })
                )
              ),
              e(R.Tooltip, null),
              e(R.Legend, { iconType: 'circle', wrapperStyle: { paddingTop: '10px' } })
            )
          );
        } else {
          // Default: Recharts Stacked Bar Chart
          chartElement = e(R.ResponsiveContainer, { width: '100%', height: '100%' },
            e(R.BarChart, {
              data: filteredData,
              margin: { top: 12, right: 12, left: -20, bottom: 0 },
              onClick: (e) => {
                if (e && e.activePayload && e.activePayload.length) {
                  handleBarClick(e.activePayload[0]);
                }
              }
            },
              e(R.CartesianGrid, { strokeDasharray: '3 3', stroke: '#1E2D5A' }),
              e(R.XAxis, {
                dataKey: 'date',
                stroke: '#8E9BB4',
                fontSize: 10,
                tickLine: false,
                interval: 4
              }),
              e(R.YAxis, {
                stroke: '#8E9BB4',
                fontSize: 10,
                tickLine: false,
                allowDecimals: false
              }),
              e(R.Tooltip, { content: e(CustomTooltip) }),
              e(R.Legend, { iconType: 'circle', wrapperStyle: { paddingTop: '8px' } }),
              e(R.Bar, {
                dataKey: 'overspeed',
                name: 'Overspeed',
                stackId: 'alerts',
                fill: '#FF1744',
                radius: [0, 0, 0, 0]
              }),
              e(R.Bar, {
                dataKey: 'sudden',
                name: 'Sudden Movement',
                stackId: 'alerts',
                fill: '#FFB300',
                radius: [0, 0, 0, 0]
              }),
              e(R.Bar, {
                dataKey: 'turn',
                name: 'Upcoming Turn',
                stackId: 'alerts',
                fill: '#00E5FF',
                radius: [0, 0, 0, 0]
              }),
              e(R.Bar, {
                dataKey: 'emergency',
                name: 'Emergency SOS',
                stackId: 'alerts',
                fill: '#E040FB',
                radius: [3, 3, 0, 0]
              })
            )
          );
        }

        const rootEl = document.getElementById('recharts-root');
        if (ReactDOM.createRoot) {
          if (!window._rechartsReactRoot) {
            window._rechartsReactRoot = ReactDOM.createRoot(rootEl);
          }
          window._rechartsReactRoot.render(chartElement);
        } else {
          ReactDOM.render(chartElement, rootEl);
        }
      }

      // Fast SVG Fallback renderer before CDN assets or if offline
      function renderFallbackSvg(data, filter) {
        const rootEl = document.getElementById('recharts-root');
        if (!rootEl) return;
        const filtered = filterDataset(data, filter);
        const maxVal = Math.max(1, ...filtered.map(d => d.total || 0));
        const barWidth = Math.max(4, Math.floor((rootEl.clientWidth || 320) / (filtered.length || 30)) - 3);

        let svgHtml = '<svg width="100%" height="100%" viewBox="0 0 340 180" style="overflow:visible;">';
        svgHtml += '<line x1="10" y1="150" x2="330" y2="150" stroke="#1E2D5A" stroke-width="1"/>';

        filtered.forEach((d, i) => {
          const x = 16 + i * 10.5;
          const h = ((d.total || 0) / maxVal) * 120;
          const y = 150 - h;
          const col = d.overspeed > 0 ? '#FF1744' : (d.sudden > 0 ? '#FFB300' : '#00E5FF');
          svgHtml += '<rect x="' + x + '" y="' + y + '" width="7" height="' + h + '" rx="2" fill="' + col + '" opacity="0.9"/>';
        });

        svgHtml += '<text x="16" y="170" fill="#8E9BB4" font-size="9">30 Days Ago</text>';
        svgHtml += '<text x="280" y="170" fill="#8E9BB4" font-size="9">Today</text>';
        svgHtml += '</svg>';
        rootEl.innerHTML = svgHtml;
      }

      window.updateRecharts = function(jsonStr, style, filter) {
        try {
          if (typeof jsonStr === 'string') {
            rawData = JSON.parse(jsonStr);
          } else if (Array.isArray(jsonStr)) {
            rawData = jsonStr;
          }
        } catch (e) {
          console.error("Parse error", e);
        }
        if (style) currentStyle = style;
        if (filter) currentFilter = filter;
        renderRechartsComponent(rawData, currentStyle, currentFilter);
      };

      // Periodic check for CDN script load
      let checkCount = 0;
      function waitForRecharts() {
        if (window.Recharts && window.React && window.ReactDOM) {
          isRechartsReady = true;
          renderRechartsComponent(rawData, currentStyle, currentFilter);
        } else if (checkCount < 30) {
          checkCount++;
          setTimeout(waitForRecharts, 150);
        } else {
          // Render SVG fallback if CDN timed out
          renderFallbackSvg(rawData, currentFilter);
        }
      }

      waitForRecharts();
    })();
  </script>
</body>
</html>
    """.trimIndent()
}

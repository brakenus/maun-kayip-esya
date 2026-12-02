package com.brakenus.maunkayipesya.ui.map

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private data class CampusLocationPin(
    val id: String,
    val name: String,
    val keyword: String,
    val latitude: Double,
    val longitude: Double
)

// Muş Alparslan Üniversitesi (MAUN) Güzeltepe Merkez Külliyesi gerçek koordinatları
private val maunCampusPins = listOf(
    CampusLocationPin("kutuphane", "Merkezi Kütüphane", "Kütüphane", 38.7704, 41.4247),
    CampusLocationPin("yemekhane", "Öğrenci Yemekhanesi", "Yemekhane", 38.7713, 41.4234),
    CampusLocationPin("muhendislik", "Mühendislik-Mimarlık Fak.", "Mühendislik", 38.7717, 41.4263),
    CampusLocationPin("spor", "Spor Salonu & Stadyum", "Spor", 38.7686, 41.4244),
    CampusLocationPin("giris", "Kampüs Yolu / Ana Giriş", "Kampüs Yolu", 38.7695, 41.4215)
)

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusMapScreen(
    items: List<LostItem>,
    onLocationFilterClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    var selectedPin by remember { mutableStateOf(maunCampusPins.first()) }
    var isSatelliteMode by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val matchingItems = remember(items, selectedPin) {
        items.filter {
            it.locationDetail.lowercase(trLocale).contains(selectedPin.keyword.lowercase(trLocale))
        }
    }

    val pinsJson = remember(items) {
        val array = JSONArray()
        maunCampusPins.forEach { pin ->
            val count = items.count {
                it.locationDetail.lowercase(trLocale).contains(pin.keyword.lowercase(trLocale))
            }
            array.put(
                JSONObject().apply {
                    put("id", pin.id)
                    put("name", pin.name)
                    put("lat", pin.latitude)
                    put("lng", pin.longitude)
                    put("count", count)
                }
            )
        }
        array.toString()
    }

    val mapHtml = remember(pinsJson) { buildSelfContainedMaunMapHtml(pinsJson) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.stopLoading()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "MAUN Kampüs Haritası",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isSatelliteMode) {
                                "Muş Alparslan Üniversitesi • Uydu Hibrit"
                            } else {
                                "Muş Alparslan Üniversitesi • Sokak Haritası"
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaunCrimson)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        settings.loadsImagesAutomatically = true
                        settings.blockNetworkImage = false
                        webChromeClient = WebChromeClient()
                        webViewClient = WebViewClient()

                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onPinSelected(pinId: String) {
                                    post {
                                        val found = maunCampusPins.firstOrNull { it.id == pinId }
                                        if (found != null) {
                                            selectedPin = found
                                        }
                                    }
                                }
                            },
                            "MaunBridge"
                        )

                        loadDataWithBaseURL(
                            "https://server.arcgisonline.com/",
                            mapHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                        webViewRef = this
                    }
                }
            )

            // Üst Hızlı Bina Geçiş Çipleri
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                maunCampusPins.forEach { pin ->
                    val isSelected = pin == selectedPin
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                selectedPin = pin
                                webViewRef?.evaluateJavascript(
                                    "window.focusPin('${pin.id}')",
                                    null
                                )
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) MaunCrimson else Color.White.copy(alpha = 0.96f),
                        border = if (isSelected) null else BorderStroke(1.dp, MaunBorder),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = pin.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaunTextDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Sağdaki Uydu/Harita Katmanı + Yakınlaştırma ve Odak Kontrolleri
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSatelliteMode) MaunCrimson else Color.White,
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            isSatelliteMode = !isSatelliteMode
                            webViewRef?.evaluateJavascript(
                                "window.setSatelliteMode($isSatelliteMode)",
                                null
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = "Uydu / Harita Değiştir",
                            tint = if (isSatelliteMode) Color.White else MaunCrimson
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Column {
                        IconButton(
                            onClick = {
                                webViewRef?.evaluateJavascript("window.zoomInMap()", null)
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Yakınlaştır", tint = MaunTextDark)
                        }
                        IconButton(
                            onClick = {
                                webViewRef?.evaluateJavascript("window.zoomOutMap()", null)
                            }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Uzaklaştır", tint = MaunTextDark)
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            selectedPin = maunCampusPins.first()
                            webViewRef?.evaluateJavascript("window.resetCampusView()", null)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "MAUN Külliyesine Odakla",
                            tint = MaunCrimson
                        )
                    }
                }
            }

            // Alt Seçili Konum Bilgi Kartı
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable { onLocationFilterClick(selectedPin.keyword) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaunRoseSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = MaunCrimson
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedPin.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        val lostCount = matchingItems.count { it.status == ItemStatus.LOST }
                        val foundOrSecCount = matchingItems.count {
                            it.status == ItemStatus.FOUND || it.status == ItemStatus.AT_SECURITY
                        }
                        Text(
                            text = if (matchingItems.isEmpty()) {
                                "Bu konumda henüz aktif ilan yok • Tümünü gör"
                            } else {
                                "${matchingItems.size} İlan ($lostCount Kayıp, $foundOrSecCount Bulundu/Danışma)"
                            },
                            fontSize = 12.sp,
                            color = MaunTextMuted
                        )
                    }

                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "İlanları Gör",
                        tint = MaunCrimson
                    )
                }
            }
        }
    }
}

/**
 * Harici CDN (unpkg/cdnjs) gerektirmeyen, tamamen kendi içinde çalışan
 * Web Mercator Uydu Hibrit & Sokak Haritası motoru.
 */
private fun buildSelfContainedMaunMapHtml(pinsJson: String): String = """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<style>
  * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
  html, body { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: #263238; touch-action: none; }
  #viewport { position: relative; width: 100%; height: 100%; overflow: hidden; }
  #tiles, #overlays, #pins { position: absolute; inset: 0; pointer-events: none; }
  #pins { pointer-events: auto; }
  .tile { position: absolute; width: 256px; height: 256px; user-select: none; -webkit-user-drag: none; }
  .pin-btn {
    position: absolute; transform: translate(-50%, -65%);
    display: flex; flex-direction: column; align-items: center;
    cursor: pointer; z-index: 10;
  }
  .pin-dot {
    width: 30px; height: 30px; border-radius: 50%;
    background: #9E1329; border: 3px solid #ffffff;
    box-shadow: 0 3px 10px rgba(0,0,0,0.45);
    display: flex; align-items: center; justify-content: center;
    color: #fff; font: 800 12px/1 sans-serif;
    transition: transform 0.15s ease, background 0.15s ease;
  }
  .pin-btn.active .pin-dot { background: #0D9488; transform: scale(1.18); }
  .pin-lbl {
    margin-top: 4px; padding: 2px 7px; border-radius: 8px;
    background: rgba(15, 23, 42, 0.84); color: #fff;
    font: 700 11px/1.2 sans-serif; white-space: nowrap;
    box-shadow: 0 2px 6px rgba(0,0,0,0.35);
  }
  #credit {
    position: absolute; left: 8px; bottom: 88px; z-index: 5;
    background: rgba(0,0,0,0.45); color: rgba(255,255,255,0.85);
    padding: 2px 6px; border-radius: 6px; font: 500 9px sans-serif;
    pointer-events: none;
  }
</style>
</head>
<body>
<div id="viewport">
  <div id="tiles"></div>
  <div id="overlays"></div>
  <div id="pins"></div>
  <div id="credit">Esri Satellite • OpenStreetMap</div>
</div>
<script>
(function() {
  var TILE_SIZE = 256;
  var centerLat = 38.7704;
  var centerLng = 41.4247;
  var zoom = 16;
  var minZoom = 13;
  var maxZoom = 18;
  var satelliteMode = true;
  var pins = $pinsJson;
  var activeId = pins.length > 0 ? pins[0].id : '';

  var viewport = document.getElementById('viewport');
  var tilesEl = document.getElementById('tiles');
  var overlaysEl = document.getElementById('overlays');
  var pinsEl = document.getElementById('pins');

  function project(lat, lng, z) {
    var scale = TILE_SIZE * Math.pow(2, z);
    var x = (lng + 180) / 360 * scale;
    var rad = lat * Math.PI / 180;
    var y = (1 - Math.log(Math.tan(rad) + 1 / Math.cos(rad)) / Math.PI) / 2 * scale;
    return { x: x, y: y };
  }

  function unproject(px, py, z) {
    var scale = TILE_SIZE * Math.pow(2, z);
    var lng = px / scale * 360 - 180;
    var n = Math.PI - 2 * Math.PI * py / scale;
    var lat = 180 / Math.PI * Math.atan(0.5 * (Math.exp(n) - Math.exp(-n)));
    return { lat: lat, lng: lng };
  }

  function baseTileUrl(z, x, y) {
    if (satelliteMode) {
      return 'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/' + z + '/' + y + '/' + x;
    }
    var sub = ['a', 'b', 'c'][Math.abs(x + y) % 3];
    return 'https://' + sub + '.basemaps.cartocdn.com/rastertiles/voyager/' + z + '/' + x + '/' + y + '.png';
  }

  function labelTileUrl(z, x, y) {
    return 'https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/' + z + '/' + y + '/' + x;
  }

  function roadTileUrl(z, x, y) {
    return 'https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Transportation/MapServer/tile/' + z + '/' + y + '/' + x;
  }

  var tileCache = {};
  function render() {
    var w = viewport.clientWidth || window.innerWidth || 360;
    var h = viewport.clientHeight || window.innerHeight || 640;
    var c = project(centerLat, centerLng, zoom);
    var topLeftX = c.x - w / 2;
    var topLeftY = c.y - h / 2;

    var startCol = Math.floor(topLeftX / TILE_SIZE);
    var endCol = Math.floor((topLeftX + w) / TILE_SIZE);
    var startRow = Math.floor(topLeftY / TILE_SIZE);
    var endRow = Math.floor((topLeftY + h) / TILE_SIZE);
    var maxTile = Math.pow(2, zoom);

    var needed = {};
    for (var col = startCol; col <= endCol; col++) {
      for (var row = startRow; row <= endRow; row++) {
        if (row < 0 || row >= maxTile) continue;
        var normCol = ((col % maxTile) + maxTile) % maxTile;
        var left = Math.round(col * TILE_SIZE - topLeftX);
        var top = Math.round(row * TILE_SIZE - topLeftY);

        var bKey = (satelliteMode ? 'sat:' : 'str:') + zoom + ':' + normCol + ':' + row;
        needed[bKey] = true;
        if (!tileCache[bKey]) {
          var img = document.createElement('img');
          img.className = 'tile';
          img.src = baseTileUrl(zoom, normCol, row);
          tilesEl.appendChild(img);
          tileCache[bKey] = img;
        }
        tileCache[bKey].style.left = left + 'px';
        tileCache[bKey].style.top = top + 'px';

        if (satelliteMode) {
          var rKey = 'rd:' + zoom + ':' + normCol + ':' + row;
          needed[rKey] = true;
          if (!tileCache[rKey]) {
            var rImg = document.createElement('img');
            rImg.className = 'tile';
            rImg.src = roadTileUrl(zoom, normCol, row);
            overlaysEl.appendChild(rImg);
            tileCache[rKey] = rImg;
          }
          tileCache[rKey].style.left = left + 'px';
          tileCache[rKey].style.top = top + 'px';

          var lKey = 'lb:' + zoom + ':' + normCol + ':' + row;
          needed[lKey] = true;
          if (!tileCache[lKey]) {
            var lImg = document.createElement('img');
            lImg.className = 'tile';
            lImg.src = labelTileUrl(zoom, normCol, row);
            overlaysEl.appendChild(lImg);
            tileCache[lKey] = lImg;
          }
          tileCache[lKey].style.left = left + 'px';
          tileCache[lKey].style.top = top + 'px';
        }
      }
    }

    Object.keys(tileCache).forEach(function(k) {
      if (!needed[k]) {
        if (tileCache[k].parentNode) tileCache[k].parentNode.removeChild(tileCache[k]);
        delete tileCache[k];
      }
    });

    // Pinleri konumlandır
    pins.forEach(function(p) {
      var pt = project(p.lat, p.lng, zoom);
      var el = document.getElementById('pin-' + p.id);
      if (!el) {
        el = document.createElement('div');
        el.id = 'pin-' + p.id;
        el.className = 'pin-btn';
        el.innerHTML = '<div class="pin-dot">' + (p.count > 0 ? p.count : '•') + '</div><div class="pin-lbl">' + p.name + '</div>';
        el.addEventListener('click', function(ev) {
          ev.stopPropagation();
          activeId = p.id;
          centerLat = p.lat;
          centerLng = p.lng;
          if (zoom < 17) zoom = 17;
          render();
          if (window.MaunBridge) window.MaunBridge.onPinSelected(p.id);
        });
        pinsEl.appendChild(el);
      }
      el.className = p.id === activeId ? 'pin-btn active' : 'pin-btn';
      el.style.left = Math.round(pt.x - topLeftX) + 'px';
      el.style.top = Math.round(pt.y - topLeftY) + 'px';
    });
  }

  // Dokunmatik sürükleme (Pan) + Çift parmak yakınlaştırma (Pinch)
  var dragging = false, lastX = 0, lastY = 0, pinchDist = 0;
  viewport.addEventListener('touchstart', function(e) {
    if (e.touches.length === 1) {
      dragging = true;
      lastX = e.touches[0].clientX;
      lastY = e.touches[0].clientY;
    } else if (e.touches.length === 2) {
      dragging = false;
      var dx = e.touches[0].clientX - e.touches[1].clientX;
      var dy = e.touches[0].clientY - e.touches[1].clientY;
      pinchDist = Math.hypot(dx, dy);
    }
  }, { passive: true });

  viewport.addEventListener('touchmove', function(e) {
    if (e.touches.length === 1 && dragging) {
      var nx = e.touches[0].clientX;
      var ny = e.touches[0].clientY;
      var c = project(centerLat, centerLng, zoom);
      var next = unproject(c.x - (nx - lastX), c.y - (ny - lastY), zoom);
      centerLat = next.lat;
      centerLng = next.lng;
      lastX = nx;
      lastY = ny;
      render();
    } else if (e.touches.length === 2 && pinchDist > 0) {
      var dx = e.touches[0].clientX - e.touches[1].clientX;
      var dy = e.touches[0].clientY - e.touches[1].clientY;
      var nd = Math.hypot(dx, dy);
      if (nd - pinchDist > 55 && zoom < maxZoom) {
        zoom += 1;
        pinchDist = nd;
        render();
      } else if (pinchDist - nd > 55 && zoom > minZoom) {
        zoom -= 1;
        pinchDist = nd;
        render();
      }
    }
  }, { passive: true });

  viewport.addEventListener('touchend', function() { dragging = false; pinchDist = 0; });

  window.focusPin = function(id) {
    var found = pins.find(function(p) { return p.id === id; });
    if (found) {
      activeId = id;
      centerLat = found.lat;
      centerLng = found.lng;
      if (zoom < 17) zoom = 17;
      render();
    }
  };

  window.setSatelliteMode = function(sat) {
    satelliteMode = !!sat;
    render();
  };

  window.zoomInMap = function() {
    if (zoom < maxZoom) { zoom += 1; render(); }
  };

  window.zoomOutMap = function() {
    if (zoom > minZoom) { zoom -= 1; render(); }
  };

  window.resetCampusView = function() {
    activeId = pins.length > 0 ? pins[0].id : '';
    centerLat = 38.7704;
    centerLng = 41.4247;
    zoom = 16;
    render();
  };

  window.addEventListener('resize', render);
  render();
})();
</script>
</body>
</html>
""".trimIndent()

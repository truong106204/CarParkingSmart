package com.example.carparkingsmart

import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.MapTileIndex

/**
 * Nguồn ảnh bản đồ của ứng dụng.
 *
 * VÌ SAO CẦN FILE NÀY: máy chủ OpenStreetMap chặn các ứng dụng không tự giới thiệu đúng cách
 * (ảnh bản đồ trả về chữ "403 Access blocked"). Thư viện osmdroid với nguồn MAPNIK mặc định luôn gửi
 * User-Agent = "<tên gói>/<versionCode>" = "com.example.carparkingsmart/1" — một tên mặc định của
 * Android Studio, KHÔNG nói được đây là ứng dụng nào nên rất dễ bị chặn, và giá trị
 * Configuration.userAgentValue đặt trong code bị bỏ qua. Nguồn bên dưới dùng User-Agent riêng.
 */
object MapTiles {

    /** User-Agent nêu rõ ứng dụng + nơi liên hệ (chính sách tile của OpenStreetMap yêu cầu điều này). */
    const val USER_AGENT = "EVChargingSmart/1.0 (Android; +https://github.com/truong106204/CarParkingSmart)"

    /**
     * (Khuyên dùng khi phát hành thật) Dán key MapTiler MIỄN PHÍ (đăng ký tại maptiler.com) vào đây
     * để bản đồ ổn định, không phụ thuộc máy chủ tình nguyện của OpenStreetMap.
     * Để trống = dùng OpenStreetMap.
     */
    private const val MAPTILER_KEY = ""

    val standard: OnlineTileSourceBase by lazy {
        if (MAPTILER_KEY.isNotBlank()) {
            object : OnlineTileSourceBase(
                "MapTiler-Streets", 0, 19, 256, ".png",
                arrayOf("https://api.maptiler.com/maps/streets-v2/"),
                "© MapTiler © OpenStreetMap contributors"
            ) {
                override fun getTileURLString(pMapTileIndex: Long): String =
                    baseUrl +
                        MapTileIndex.getZoom(pMapTileIndex) + "/" +
                        MapTileIndex.getX(pMapTileIndex) + "/" +
                        MapTileIndex.getY(pMapTileIndex) +
                        mImageFilenameEnding + "?key=" + MAPTILER_KEY
            }
        } else {
            // Giống MAPNIK nhưng KHÔNG ép User-Agent thành tên gói → dùng USER_AGENT ở trên
            XYTileSource(
                "OSM-EVCharging", 0, 19, 256, ".png",
                arrayOf("https://tile.openstreetmap.org/"),
                "© OpenStreetMap contributors",
                TileSourcePolicy(
                    2, // tối đa 2 kết nối đồng thời, đúng chính sách của OpenStreetMap
                    TileSourcePolicy.FLAG_NO_BULK or
                        TileSourcePolicy.FLAG_NO_PREVENTIVE or
                        TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
                )
            )
        }
    }
}

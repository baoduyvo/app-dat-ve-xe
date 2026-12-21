import 'dart:io';

import 'package:cached_network_image/cached_network_image.dart';
import 'package:flutter/material.dart';
import 'package:flutter_cache_manager/flutter_cache_manager.dart';
import 'package:path_provider/path_provider.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class AppImageCacheManager extends CacheManager with ImageCacheManager {
  AppImageCacheManager()
    : super(
        Config(
          'app_image_cache',
          stalePeriod: const Duration(days: 7),
          maxNrOfCacheObjects: 200,
          repo: JsonCacheInfoRepository(databaseName: 'app_image_cache'),
          fileService: HttpFileService(),
        ),
      );
}

class AppImage extends StatelessWidget {
  final String? imageUrl;
  final double? width;
  final double? height;
  final BoxFit fit;
  final FilterQuality filterQuality;
  final bool isStaticImage;
  final BorderRadius? borderRadius;
  final Color? backgroundColor;

  final Widget? placeholder;
  final Widget? errorWidget;

  static final AppImageCacheManager _cacheManager = AppImageCacheManager();

  const AppImage({
    super.key,
    this.imageUrl,
    this.width,
    this.height,
    this.fit = BoxFit.cover,
    this.filterQuality = FilterQuality.high,
    this.isStaticImage = false,
    this.borderRadius,
    this.backgroundColor,
    this.placeholder,
    this.errorWidget,
  });

  /// Factory constructor for network images
  factory AppImage.network(
    String url, {
    double? width,
    double? height,
    BoxFit fit = BoxFit.cover,
    BorderRadius? borderRadius,
  }) {
    return AppImage(
      imageUrl: url,
      width: width,
      height: height,
      fit: fit,
      borderRadius: borderRadius,
    );
  }

  /// Factory constructor for asset images
  factory AppImage.asset(
    String assetPath, {
    double? width,
    double? height,
    BoxFit fit = BoxFit.cover,
    BorderRadius? borderRadius,
  }) {
    return AppImage(
      imageUrl: 'asset://$assetPath',
      width: width,
      height: height,
      fit: fit,
      borderRadius: borderRadius,
      isStaticImage: true,
    );
  }

  /// Factory constructor for circular avatar
  factory AppImage.avatar(String? url, {required double size, double? radius}) {
    debugPrint('Avatar URL: $url');
    final safeUrl = (url != null && url.trim().isNotEmpty)
        ? url
        : 'https://placehold.net/avatar.png';

    return AppImage(
      imageUrl: safeUrl,
      width: size,
      height: size,
      fit: BoxFit.cover,
      borderRadius: BorderRadius.circular(radius ?? 500),
    );
  }

  @override
  Widget build(BuildContext context) {
    Widget imageWidget = _buildImageWidget();

    // Apply border radius if specified
    if (borderRadius != null) {
      imageWidget = ClipRRect(borderRadius: borderRadius!, child: imageWidget);
    }

    // Apply background color if specified
    if (backgroundColor != null) {
      imageWidget = Container(
        width: width,
        height: height,
        color: backgroundColor,
        child: imageWidget,
      );
    }

    // Optimize static images with RepaintBoundary
    return isStaticImage ? RepaintBoundary(child: imageWidget) : imageWidget;
  }

  Widget _buildImageWidget() {
    final url = imageUrl?.trim();

    // Handle null or empty URL
    if (url == null || url.isEmpty) {
      return _buildPlaceholder();
    }

    // Handle network images (http/https)
    if (url.startsWith('http://') || url.startsWith('https://')) {
      return _buildNetworkImage(url);
    }

    // Handle asset images
    return _buildAssetImage(url);
  }

  /// Build network image with caching
  Widget _buildNetworkImage(String url) {
    return CachedNetworkImage(
      imageUrl: url,
      width: width,
      height: height,
      fit: fit,
      filterQuality: filterQuality,
      cacheManager: _cacheManager,
      placeholder: (context, url) {
        return placeholder ?? _buildLoadingPlaceholder();
      },
      errorWidget: (context, url, error) {
        debugPrint('Network image error: $url - $error');
        return errorWidget ?? _buildErrorWidget();
      },
      fadeInDuration: const Duration(milliseconds: 300),
      fadeOutDuration: const Duration(milliseconds: 100),
      memCacheWidth: width != null ? (width! * 2).toInt() : null,
      memCacheHeight: height != null ? (height! * 2).toInt() : null,
      maxWidthDiskCache: 1000,
      maxHeightDiskCache: 1000,
    );
  }

  /// Build asset image
  Widget _buildAssetImage(String assetPath) {
    // Remove "asset://" prefix if present
    final cleanPath = assetPath.startsWith('asset://')
        ? assetPath.replaceFirst('asset://', '')
        : assetPath;

    // Add assets/images/ prefix if not present
    final fullPath = cleanPath.startsWith('assets/')
        ? cleanPath
        : 'assets/images/$cleanPath';

    return Image.asset(
      fullPath,
      width: width,
      height: height,
      fit: fit,
      filterQuality: filterQuality,
      errorBuilder: (context, error, stackTrace) {
        debugPrint('Asset image error: $fullPath - $error');
        return errorWidget ?? _buildErrorWidget();
      },
    );
  }

  /// Build loading placeholder
  Widget _buildLoadingPlaceholder() {
    return Container(
      width: width,
      height: height,
      color: AppColor.muted.withValues(alpha: 0.1),
      child: Center(
        child: SizedBox(
          width: 30,
          height: 30,
          child: CircularProgressIndicator(
            strokeWidth: 2.5,
            valueColor: AlwaysStoppedAnimation<Color>(
              AppColor.primary.withValues(alpha: 0.7),
            ),
          ),
        ),
      ),
    );
  }

  /// Build default placeholder (for null/empty URLs)
  Widget _buildPlaceholder() {
    return Container(
      width: width,
      height: height,
      color: AppColor.muted.withValues(alpha: 0.1),
      child: Center(
        child: Image.network(
          'https://placehold.net/default.png',
          width: width != null ? width! * 0.5 : 80,
          height: height != null ? height! * 0.5 : 80,
          fit: BoxFit.contain,
          errorBuilder: (context, error, stackTrace) {
            // Fallback if even placeholder fails
            return Icon(
              Icons.image_outlined,
              size: width != null ? width! * 0.4 : 60,
              color: AppColor.muted,
            );
          },
        ),
      ),
    );
  }

  /// Build error widget
  Widget _buildErrorWidget() {
    return Container(
      width: width,
      height: height,
      color: AppColor.muted.withValues(alpha: 0.1),
      child: Center(
        child: Icon(
          Icons.broken_image_outlined,
          size: width != null ? width! * 0.5 : 50,
          color: AppColor.muted,
        ),
      ),
    );
  }

  /// Clear all cached images
  static Future<void> clearCache() async {
    await _cacheManager.emptyCache();
    debugPrint('AppImage cache cleared');
  }

  /// Clear specific image from cache
  static Future<void> clearImageCache(String url) async {
    await _cacheManager.removeFile(url);
    debugPrint('Cleared cache for: $url');
  }

  /// Get cache size
  static Future<double> getCacheSize() async {
    final cacheDir = await getTemporaryDirectory();
    final imageCacheDir = Directory(cacheDir.path);

    double totalSize = 0;

    if (imageCacheDir.existsSync()) {
      await for (final entity in imageCacheDir.list(recursive: true)) {
        if (entity is File) {
          totalSize += await entity.length();
        }
      }
    }

    // return MB
    return totalSize / (1024 * 1024);
  }
}

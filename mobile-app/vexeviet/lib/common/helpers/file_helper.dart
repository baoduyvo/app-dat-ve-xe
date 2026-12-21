import 'dart:io';
import 'dart:typed_data';
import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:vexeviet/common/enums/file_content_type_enum.dart';

/// Result classes for better error handling
class FileUploadResult {
  final bool isSuccess;
  final bool isCancelled;
  final String? errorMessage;
  final File? file;
  final List<File>? files;
  final bool isMultiple;

  FileUploadResult._({
    required this.isSuccess,
    required this.isCancelled,
    this.errorMessage,
    this.file,
    this.files,
    this.isMultiple = false,
  });

  factory FileUploadResult.success(dynamic fileData,
      {bool isMultiple = false}) {
    if (isMultiple && fileData is List<File>) {
      return FileUploadResult._(
        isSuccess: true,
        isCancelled: false,
        files: fileData,
        isMultiple: true,
      );
    } else if (!isMultiple && fileData is File) {
      return FileUploadResult._(
        isSuccess: true,
        isCancelled: false,
        file: fileData,
        isMultiple: false,
      );
    } else {
      return FileUploadResult.error('Invalid file data type');
    }
  }

  factory FileUploadResult.error(String message) {
    return FileUploadResult._(
      isSuccess: false,
      isCancelled: false,
      errorMessage: message,
    );
  }

  factory FileUploadResult.cancelled() {
    return FileUploadResult._(
      isSuccess: false,
      isCancelled: true,
    );
  }
}

class FileValidationResult {
  final bool isValid;
  final String errorMessage;

  FileValidationResult._(this.isValid, this.errorMessage);

  factory FileValidationResult.valid() {
    return FileValidationResult._(true, '');
  }

  factory FileValidationResult.invalid(String message) {
    return FileValidationResult._(false, message);
  }
}

class FileHelper {
  static FileHelper? _instance;

  FileHelper._internal();

  factory FileHelper() {
    _instance ??= FileHelper._internal();
    return _instance!;
  }

  // File size constants (in bytes)
  static const int _maxAudioSize = 50 * 1024 * 1024; // 50MB
  static const int _maxVideoSize = 100 * 1024 * 1024; // 100MB
  static const int _maxPhotoSize = 10 * 1024 * 1024; // 10MB
  static const int _maxDocumentSize = 20 * 1024 * 1024; // 20MB

  // Supported file extensions
  static const Map<FileContentTypeEnum, List<String>> _supportedExtensions = {
    FileContentTypeEnum.video: [
      'mp4',
      'mov',
      'avi',
      'mkv',
      'wmv',
      'flv',
      '3gp',
      'webm'
    ],
    FileContentTypeEnum.photo: [
      'jpg',
      'jpeg',
      'png',
      'gif',
      'bmp',
      'webp',
      'svg'
    ],
    FileContentTypeEnum.audio: [
      'mp3',
      'wav',
      'aac',
      'm4a',
      'flac',
      'ogg',
      'wma',
      'opus'
    ],
    FileContentTypeEnum.document: [
      'pdf',
      'doc',
      'docx',
      'xls',
      'xlsx',
      'ppt',
      'pptx',
      'txt'
    ],
  };

  /// Pick a file based on content type
  Future<FilePickerResult?> pickFile({
    required FileContentTypeEnum contentType,
    bool allowMultiple = false,
    List<String>? allowedExtensions,
  }) async {
    try {
      FileType fileType = _getFileType(contentType);

      return await FilePicker.platform.pickFiles(
        type: fileType,
        allowMultiple: allowMultiple,
        allowedExtensions:
            allowedExtensions ?? _supportedExtensions[contentType],
      );
    } catch (e) {
      debugPrint('Error picking file: $e');
      return null;
    }
  }

  /// Pick an image from gallery or camera
  Future<XFile?> pickImage({
    ImageSource source = ImageSource.gallery,
    int imageQuality = 80,
    double? maxWidth,
    double? maxHeight,
  }) async {
    try {
      final ImagePicker picker = ImagePicker();
      return await picker.pickImage(
        source: source,
        imageQuality: imageQuality,
        maxWidth: maxWidth,
        maxHeight: maxHeight,
      );
    } catch (e) {
      debugPrint('Error picking image: $e');
      return null;
    }
  }

  /// Pick multiple images
  Future<List<XFile>?> pickMultipleImages({
    int imageQuality = 80,
    double? maxWidth,
    double? maxHeight,
  }) async {
    try {
      final ImagePicker picker = ImagePicker();
      return await picker.pickMultiImage(
        imageQuality: imageQuality,
        maxWidth: maxWidth,
        maxHeight: maxHeight,
      );
    } catch (e) {
      debugPrint('Error picking multiple images: $e');
      return null;
    }
  }

  /// Process picker result
  List<File> _processPickerResult(FilePickerResult result) {
    return result.files
        .where((file) => file.path != null)
        .map((file) => File(file.path!))
        .toList();
  }

  /// Get files from picker
  Future<List<File>> _getFilesFromPicker(
      FileContentTypeEnum contentType, bool allowMultiple) async {
    final result =
        await pickFile(contentType: contentType, allowMultiple: allowMultiple);
    return result != null ? _processPickerResult(result) : [];
  }

  /// Comprehensive file upload handler
  Future<FileUploadResult> handleFileUpload({
    required FileContentTypeEnum contentType,
    bool allowMultiple = false,
    ImageSource imageSource = ImageSource.gallery,
    Function(String)? onError,
  }) async {
    try {
      List<File> selectedFiles = [];
      selectedFiles = await _getFilesFromPicker(contentType, allowMultiple);

      if (selectedFiles.isEmpty) {
        return FileUploadResult.cancelled();
      }

      // Validate files
      final validationResult = await _validateFiles(selectedFiles, contentType);
      if (!validationResult.isValid) {
        onError?.call(validationResult.errorMessage);
        return FileUploadResult.error(validationResult.errorMessage);
      }

      return FileUploadResult.success(
        allowMultiple ? selectedFiles : selectedFiles.first,
        isMultiple: allowMultiple,
      );
    } catch (e) {
      final errorMessage = 'Error uploading file: $e';
      onError?.call(errorMessage);
      return FileUploadResult.error(errorMessage);
    }
  }

  /// Validate file size
  Future<bool> isFileSizeExceeded(File file, int maxSizeInBytes) async {
    try {
      final int fileSize = await file.length();
      return fileSize > maxSizeInBytes;
    } catch (e) {
      debugPrint('Error checking file size: $e');
      return true;
    }
  }

  /// Validate file type by extension
  bool isValidFileType(String filePath, FileContentTypeEnum contentType) {
    final String extension = getFileExtension(filePath);
    return _supportedExtensions[contentType]?.contains(extension) ?? false;
  }

  /// Get file size in bytes
  Future<int> getFileSize(File file) async {
    try {
      return await file.length();
    } catch (e) {
      debugPrint('Error getting file size: $e');
      return 0;
    }
  }

  /// Get formatted file size string
  Future<String> getFormattedFileSize(File file) async {
    final int bytes = await getFileSize(file);
    return formatFileSize(bytes);
  }

  /// Format file size from bytes to human readable string
  String formatFileSize(int bytes) {
    if (bytes <= 0) return '0 B';

    const List<String> units = ['B', 'KB', 'MB', 'GB', 'TB'];
    int unitIndex = 0;
    double size = bytes.toDouble();

    while (size >= 1024 && unitIndex < units.length - 1) {
      size /= 1024;
      unitIndex++;
    }

    return '${size.toStringAsFixed(unitIndex == 0 ? 0 : 1)} ${units[unitIndex]}';
  }

  /// Extract file name from path
  String getFileName(String filePath) {
    if (filePath.isEmpty) return '';
    final normalizedPath = filePath.replaceAll('\\', '/');
    final segments = normalizedPath.split('/');
    return segments.isNotEmpty ? segments.last : '';
  }

  /// Get file extension
  String getFileExtension(String filePath) {
    final fileName = getFileName(filePath);
    final dotIndex = fileName.lastIndexOf('.');
    return (dotIndex != -1 && dotIndex < fileName.length - 1)
        ? fileName.substring(dotIndex + 1).toLowerCase()
        : '';
  }

  /// Check if file exists
  Future<bool> fileExists(String filePath) async {
    try {
      return await File(filePath).exists();
    } catch (e) {
      debugPrint('Error checking file existence: $e');
      return false;
    }
  }

  /// Delete file
  Future<bool> deleteFile(String filePath) async {
    try {
      final file = File(filePath);
      if (await file.exists()) {
        await file.delete();
        return true;
      }
      return false;
    } catch (e) {
      debugPrint('Error deleting file: $e');
      return false;
    }
  }

  /// Copy file to new location
  Future<File?> copyFile(String sourcePath, String destinationPath) async {
    try {
      final sourceFile = File(sourcePath);
      if (await sourceFile.exists()) {
        return await sourceFile.copy(destinationPath);
      }
      return null;
    } catch (e) {
      debugPrint('Error copying file: $e');
      return null;
    }
  }

  /// Move file to new location
  Future<File?> moveFile(String sourcePath, String destinationPath) async {
    try {
      final sourceFile = File(sourcePath);
      if (await sourceFile.exists()) {
        final copiedFile = await sourceFile.copy(destinationPath);
        await sourceFile.delete();
        return copiedFile;
      }
      return null;
    } catch (e) {
      debugPrint('Error moving file: $e');
      return null;
    }
  }

  /// Read file as bytes
  Future<Uint8List?> readFileAsBytes(String filePath) async {
    try {
      final file = File(filePath);
      if (await file.exists()) {
        return await file.readAsBytes();
      }
      return null;
    } catch (e) {
      debugPrint('Error reading file as bytes: $e');
      return null;
    }
  }

  /// Read file as string
  Future<String?> readFileAsString(String filePath) async {
    try {
      final file = File(filePath);
      if (await file.exists()) {
        return await file.readAsString();
      }
      return null;
    } catch (e) {
      debugPrint('Error reading file as string: $e');
      return null;
    }
  }

  /// Get max file size for content type
  int getMaxFileSize(FileContentTypeEnum contentType) {
    switch (contentType) {
      case FileContentTypeEnum.audio:
        return _maxAudioSize;
      case FileContentTypeEnum.video:
        return _maxVideoSize;
      case FileContentTypeEnum.photo:
        return _maxPhotoSize;
      case FileContentTypeEnum.document:
        return _maxDocumentSize;
    }
  }

  /// Private helper methods
  FileType _getFileType(FileContentTypeEnum contentType) {
    switch (contentType) {
      case FileContentTypeEnum.video:
        return FileType.video;
      case FileContentTypeEnum.audio:
        return FileType.audio;
      case FileContentTypeEnum.photo:
        return FileType.image;
      case FileContentTypeEnum.document:
        return FileType.custom;
    }
  }

  /// Validate files
  Future<FileValidationResult> _validateFiles(
      List<File> files, FileContentTypeEnum contentType) async {
    final maxSize = getMaxFileSize(contentType);

    for (final file in files) {
      // Check file size
      if (await isFileSizeExceeded(file, maxSize)) {
        return FileValidationResult.invalid(
            'File size exceeds limit (${formatFileSize(maxSize)}): ${getFileName(file.path)}');
      }

      // Check file type
      if (!isValidFileType(file.path, contentType)) {
        return FileValidationResult.invalid(
            'Invalid file type: ${getFileName(file.path)}');
      }
    }

    return FileValidationResult.valid();
  }
}

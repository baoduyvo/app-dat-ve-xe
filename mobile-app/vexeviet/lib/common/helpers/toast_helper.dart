import 'package:flutter/material.dart';
import 'package:toastification/toastification.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

class ToastHelper {
  static void showCommonToast(BuildContext context, String message) {
    showToast(
      context,
      message,
      type: ToastificationType.info,
      hideIcon: true,
      backgroundColor: AppColor.primary,
      messageColor: AppColor.white,
    );
  }

  static void showSuccessToast(BuildContext context, String message) {
    showToast(context, message, type: ToastificationType.success);
  }

  static void showErrorToast(BuildContext context, String message) {
    showToast(context, message, type: ToastificationType.error);
  }

  static void showWarningToast(BuildContext context, String message) {
    showToast(context, message, type: ToastificationType.warning);
  }

  static void showInfoToast(BuildContext context, String message) {
    showToast(context, message, type: ToastificationType.info);
  }

  static void showToast(
    BuildContext context,
    String message, {
    ToastificationType? type,
    Color? messageColor,
    Color? backgroundColor,
    bool hideIcon = false,
  }) {
    toastification.show(
        context: context,
        type: type,
        title: Text(
          message,
          style: context.textStyle14.copyWith(color: messageColor),
        ),
        icon: hideIcon ? const SizedBox.shrink() : null,
        closeButton: ToastCloseButton(
          showType:
              hideIcon ? CloseButtonShowType.none : CloseButtonShowType.always,
        ),
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
        backgroundColor: backgroundColor,
        autoCloseDuration: const Duration(seconds: 2),
        borderSide: BorderSide(width: 0));
  }
}

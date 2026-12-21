import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class AppBarGlobal extends StatelessWidget implements PreferredSizeWidget {
  final Color? backgroundColorAppbar;
  final Widget? title;
  final bool centerTitle;
  final Widget? widgetLeft;
  final double? leadingWidth;
  final double? toolbarHeight;
  final Widget? widgetRight;
  final TextStyle? titleTextStyle;

  const AppBarGlobal({
    super.key,
    this.backgroundColorAppbar,
    required this.title,
    required this.centerTitle,
    this.widgetLeft,
    this.leadingWidth,
    this.toolbarHeight,
    this.widgetRight,
    this.titleTextStyle,
  });

  @override
  Widget build(BuildContext context) {
    return AppBar(
      title: title,
      surfaceTintColor: Colors.transparent,
      backgroundColor: backgroundColorAppbar ?? AppColor.primary,
      centerTitle: centerTitle,
      toolbarHeight: toolbarHeight ?? 65,
      scrolledUnderElevation: 0,
      elevation: 1,
      titleTextStyle:
          titleTextStyle ??
          const TextStyle(
            color: AppColor.white,
            fontWeight: FontWeight.w500,
            fontSize: 24,
          ),
      leading: widgetLeft != null ? widgetLeft! : const SizedBox.shrink(),
      actions: [
        widgetRight != null ? widgetRight! : const SizedBox.shrink(),
        const SizedBox(width: 16),
      ],
    );
  }

  @override
  Size get preferredSize => Size.fromHeight(toolbarHeight ?? 65);
}

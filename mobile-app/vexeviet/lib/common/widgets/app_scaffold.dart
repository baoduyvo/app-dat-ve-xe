import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class AppScaffold extends StatelessWidget {
  final String? bgImage;
  final BoxFit? fixedImage;
  final PreferredSizeWidget? appBar;
  final Widget? body;
  final Color? backgroundColor;
  final bool? extendBodyBehindAppBar;
  final bool? resizeToAvoidBottomInset;
  final Widget? floatingActionButton;

  const AppScaffold({
    super.key,
    this.appBar,
    this.body,
    this.bgImage,
    this.fixedImage,
    this.backgroundColor,
    this.extendBodyBehindAppBar,
    this.resizeToAvoidBottomInset,
    this.floatingActionButton,
  });

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: appBar,
      extendBodyBehindAppBar: extendBodyBehindAppBar ?? false,
      resizeToAvoidBottomInset: resizeToAvoidBottomInset ?? true,
      floatingActionButton: floatingActionButton ?? const SizedBox.shrink(),
      body: Container(
        width: double.infinity,
        height: double.infinity,
        color: backgroundColor ?? AppColor.background,
        child: Stack(
          children: [
            bgImage != null
                ? Image.asset(
                    bgImage!,
                    fit: fixedImage ?? BoxFit.cover,
                    width: double.maxFinite,
                    height: double.maxFinite,
                  )
                : const SizedBox.shrink(),

            ///body
            if (body != null) body!,
          ],
        ),
      ),
    );
  }
}

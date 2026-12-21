import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_image.dart';

class HomeCustomerHeader extends StatelessWidget {
  const HomeCustomerHeader({super.key});

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return BlocBuilder<AuthBloc, AuthState>(
      builder: (__, state) {
        return Row(
          spacing: 12,
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Expanded(
              child: Text(
                "Xin chào ${state.userAuth.fullName ?? 'Anonymous'} 👋",
                style: context.textStyle18.copyWith(
                  fontWeight: FontWeight.w600,
                  color: colorScheme.primary,
                ),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
            ),
            AppImage.avatar(state.userAuth.avatarUrl, size: 48),
          ],
        );
      },
    );
  }
}

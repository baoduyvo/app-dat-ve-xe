import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/blocs/language/language_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_image.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/bloc/customer_profile_bloc.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/widget/language_item.dart';

class CustomerProfileScreen extends StatefulWidget {
  const CustomerProfileScreen({super.key});

  @override
  State<CustomerProfileScreen> createState() => _CustomerProfileScreenState();
}

class _CustomerProfileScreenState extends State<CustomerProfileScreen> {
  void _logout() {
    context.read<AuthBloc>().add(const LogoutEvent());
  }

  void _listenAndLogout(AuthState authState) {
    if (authState.status == AuthStatus.unauthenticated) {
      Navigator.pushNamedAndRemoveUntil(
        context,
        AppRouter.login,
        (route) => false,
      );
    }
  }

  Future<void> _refreshProfile() async {
    context.read<CustomerProfileBloc>().add(const GetProfileEvent());
    context.read<AuthBloc>().add(const FetchDataEvent());
  }

  void _changeLanguage(String languageCode) {
    context.setLocale(Locale(languageCode));
    context.read<LanguageBloc>().add(
      ChangeLanguageEvent(languageCode: languageCode),
    );
  }

  void _showLanguageDialog() {
    showModalBottomSheet(
      context: context,
      isScrollControlled: false,
      backgroundColor: Colors.transparent,
      builder: (ctx) {
        final currentLocale = context.locale;

        return Container(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 24),
          decoration: const BoxDecoration(
            color: Colors.white,
            borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              // Drag handle
              Container(
                width: 40,
                height: 4,
                margin: const EdgeInsets.only(bottom: 16),
                decoration: BoxDecoration(
                  color: Colors.grey[300],
                  borderRadius: BorderRadius.circular(2),
                ),
              ),

              Text(
                "Chọn ngôn ngữ",
                style: context.textStyle18.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 16),

              LanguageItem(
                title: "Tiếng Việt",
                subtitle: "Vietnamese",
                flag: "🇻🇳",
                locale: const Locale('vi'),
                isSelected: currentLocale.languageCode == 'vi',
                onTap: () {
                  _changeLanguage('vi');
                  Navigator.pop(context);
                },
              ),

              LanguageItem(
                title: "English",
                subtitle: "English",
                flag: "🇬🇧",
                locale: const Locale('en'),
                isSelected: currentLocale.languageCode == 'en',
                onTap: () {
                  _changeLanguage('en');
                  Navigator.pop(context);
                },
              ),

              LanguageItem(
                title: "हिन्दी",
                subtitle: "Hindi",
                flag: "🇮🇳",
                locale: const Locale('hi'),
                isSelected: currentLocale.languageCode == 'hi',
                onTap: () {
                  _changeLanguage('hi');
                  Navigator.pop(context);
                },
              ),
            ],
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Tài khoản",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
        leading: const SizedBox.shrink(),
      ),
      body: RefreshIndicator(
        onRefresh: _refreshProfile,
        child: SafeArea(
          child: Column(
            children: [
              const SizedBox(height: 24),

              // Profile Header
              BlocBuilder<CustomerProfileBloc, CustomerProfileState>(
                builder: (__, state) {
                  if (state.status == CustomerProfileStatus.loading) {
                    return const Center(child: CircularProgressIndicator());
                  }

                  final profile = state.profile;

                  return Center(
                    child: Column(
                      children: [
                        Stack(
                          children: [
                            AppImage.avatar(profile.avatarUrl, size: 80),
                            Positioned(
                              bottom: 0,
                              right: 0,
                              child: GestureDetector(
                                onTap: () async {
                                  final result = await Navigator.pushNamed(
                                    context,
                                    AppRouter.updateAvatar,
                                    arguments: profile,
                                  );
                                  if (result == true) {
                                    _refreshProfile();
                                  }
                                },
                                child: Container(
                                  padding: const EdgeInsets.all(6),
                                  decoration: BoxDecoration(
                                    color: colorScheme.primary,
                                    shape: BoxShape.circle,
                                    border: Border.all(
                                      color: Colors.white,
                                      width: 2,
                                    ),
                                  ),
                                  child: const Icon(
                                    Icons.camera_alt,
                                    size: 16,
                                    color: Colors.white,
                                  ),
                                ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 12),
                        Text(
                          profile.fullName ?? 'Anonymous',
                          style: context.textStyle18.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          profile.email,
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[700],
                          ),
                        ),
                      ],
                    ),
                  );
                },
              ),

              const SizedBox(height: 24),

              // Menu Items
              Expanded(
                child: ListView(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 8,
                  ),
                  children: [
                    BlocBuilder<CustomerProfileBloc, CustomerProfileState>(
                      builder: (__, state) {
                        return _buildMenuItem(
                          context,
                          icon: Icons.edit_outlined,
                          label: "Cập nhật hồ sơ",
                          onTap: () async {
                            final result = await Navigator.pushNamed(
                              context,
                              AppRouter.editProfile,
                              arguments: state.profile,
                            );
                            if (result == true) {
                              _refreshProfile();
                            }
                          },
                        );
                      },
                    ),
                    _buildMenuItem(
                      context,
                      icon: Icons.lock_outline,
                      label: "Đổi mật khẩu",
                      onTap: () => Navigator.pushNamed(
                        context,
                        AppRouter.changePassword,
                      ),
                    ),
                    _buildMenuItem(
                      context,
                      icon: Icons.fingerprint,
                      label: "Bảo mật & Sinh trắc học",
                      onTap: () => Navigator.pushNamed(
                        context,
                        AppRouter.biometricSetting,
                      ),
                    ),
                    _buildMenuItem(
                      context,
                      icon: Icons.history_rounded,
                      label: "Lịch sử đặt vé",
                      onTap: () {
                        Navigator.pushNamed(context, '/my-tickets');
                      },
                    ),
                    _buildMenuItem(
                      context,
                      icon: Icons.language,
                      label: "Ngôn ngữ",
                      onTap: _showLanguageDialog,
                    ),
                    _buildMenuItem(
                      context,
                      icon: Icons.logout_rounded,
                      label: "Đăng xuất",
                      iconColor: Colors.redAccent,
                      textColor: Colors.redAccent,
                      onTap: _showLogoutDialog,
                    ),
                  ],
                ),
              ),

              // Logout Button
              Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: 16,
                  vertical: 16,
                ),
                child: AppButton(
                  label: "Đăng xuất",
                  type: AppButtonType.outline,
                  onPressed: _showLogoutDialog,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _showLogoutDialog() {
    showDialog(
      context: context,
      builder: (_) => BlocConsumer<AuthBloc, AuthState>(
        listenWhen: (prev, curr) => prev.status != curr.status,
        listener: (__, state) => _listenAndLogout(state),
        buildWhen: (prev, curr) => prev.status != curr.status,
        builder: (__, state) {
          return AppDialog(
            title: "Đăng xuất",
            description: "Bạn có chắc muốn đăng xuất không?",
            type: AppDialogType.warning,
            confirmText: "Đăng xuất",
            cancelText: "Hủy",
            onCancel: () => Navigator.pop(context),
            onConfirm: _logout,
          );
        },
      ),
    );
  }

  Widget _buildMenuItem(
    BuildContext context, {
    required IconData icon,
    required String label,
    required VoidCallback onTap,
    Color? iconColor,
    Color? textColor,
  }) {
    final colorScheme = Theme.of(context).colorScheme;

    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(14),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
        margin: const EdgeInsets.only(bottom: 8),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(14),
          boxShadow: [
            BoxShadow(
              color: Colors.black.withValues(alpha: 0.04),
              blurRadius: 6,
              offset: const Offset(0, 3),
            ),
          ],
        ),
        child: Row(
          children: [
            Icon(icon, size: 22, color: iconColor ?? colorScheme.primary),
            const SizedBox(width: 14),
            Expanded(
              child: Text(
                label,
                style: context.textStyle16.copyWith(
                  fontWeight: FontWeight.w600,
                  color: textColor ?? colorScheme.onSurface,
                ),
              ),
            ),
            const Icon(Icons.chevron_right_rounded, color: Colors.grey),
          ],
        ),
      ),
    );
  }
}

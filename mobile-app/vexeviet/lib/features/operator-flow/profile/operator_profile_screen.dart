import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';

import '../../../common/di/injector.dart';
import '../models/operator_profile.dart';
import '../repositories/operator_repository.dart';
import 'operator_profile_update_screen.dart';

class OperatorProfileScreen extends StatefulWidget {
  const OperatorProfileScreen({super.key});

  @override
  State<OperatorProfileScreen> createState() => _OperatorProfileScreenState();
}

class _OperatorProfileScreenState extends State<OperatorProfileScreen> {
  OperatorRepository get _repo => getIt<OperatorRepository>();

  late Future<OperatorProfile> _profileFuture;

  @override
  void initState() {
    super.initState();
    _profileFuture = _repo.getOperatorProfile();
  }

  void _reload() {
    setState(() {
      _profileFuture = _repo.getOperatorProfile();
    });
  }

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

  void _onLogout(BuildContext context) {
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

  Future<void> _goEditProfile(OperatorProfile profile) async {
    final result = await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (_) => OperatorProfileUpdateScreen(initial: profile),
      ),
    );
    if (result == true && mounted) _reload();
  }

  // ✅ cache bust để tránh bị load ảnh cũ do cache
  String? _cacheBust(String? url) {
    final u = (url ?? '').trim();
    if (u.isEmpty) return null;
    final t = DateTime.now().millisecondsSinceEpoch;
    return u.contains('?') ? '$u&t=$t' : '$u?t=$t';
  }

  Widget _buildAvatar(ColorScheme cs, String? avatarUrl) {
    final busted = _cacheBust(avatarUrl);
    if (busted == null) {
      return CircleAvatar(
        radius: 32,
        backgroundColor: cs.primary.withValues(alpha: 0.1),
        child: const Icon(
          Icons.directions_bus_rounded,
          color: Colors.blueAccent,
          size: 36,
        ),
      );
    }

    return CircleAvatar(
      radius: 32,
      backgroundColor: cs.primary.withValues(alpha: 0.06),
      backgroundImage: NetworkImage(busted),
      onBackgroundImageError: (_, __) {},
      child: const SizedBox.shrink(),
    );
  }

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: cs.surface,
      appBar: AppBar(
        title: Text(
          "Tài khoản",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: cs.surface,
        elevation: 0,
        actions: [
          IconButton(
            tooltip: 'Tải lại',
            onPressed: _reload,
            icon: const Icon(Icons.refresh_rounded),
          ),
        ],
      ),
      body: FutureBuilder<OperatorProfile>(
        future: _profileFuture,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }

          if (snapshot.hasError) {
            return Center(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      "Không tải được thông tin tài khoản",
                      style: context.textStyle14.copyWith(
                        color: Colors.redAccent,
                        fontWeight: FontWeight.w700,
                      ),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      "${snapshot.error}",
                      style: context.textStyle12.copyWith(color: Colors.grey[700]),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 12),
                    AppButton(
                      label: "Thử lại",
                      type: AppButtonType.outline,
                      onPressed: _reload,
                    ),
                  ],
                ),
              ),
            );
          }

          final profile = snapshot.data;
          if (profile == null) {
            return const Center(child: Text('Không có dữ liệu'));
          }

          final name = (profile.fullName ?? '').trim().isNotEmpty
              ? profile.fullName!.trim()
              : (profile.email ?? '---');

          final email = profile.email ?? '---';

          final partnerCode = (profile.userName ?? '').trim().isNotEmpty
              ? profile.userName!.trim()
              : (profile.uuid != null && profile.uuid!.length >= 8)
              ? profile.uuid!.substring(0, 8).toUpperCase()
              : '---';

          final avatarUrl = profile.avatarUrl; // ✅ dùng avatarUrl từ API

          return SingleChildScrollView(
            padding: const EdgeInsets.all(16),
            child: Column(
              children: [
                Container(
                  padding: const EdgeInsets.all(16),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(16),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.05),
                        blurRadius: 8,
                        offset: const Offset(0, 3),
                      ),
                    ],
                  ),
                  child: Row(
                    children: [
                      _buildAvatar(cs, avatarUrl),
                      const SizedBox(width: 16),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              name,
                              style: context.textStyle18.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                            const SizedBox(height: 4),
                            Text(
                              email,
                              style: context.textStyle14.copyWith(
                                color: Colors.grey[700],
                              ),
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                            const SizedBox(height: 2),
                            Text(
                              "Mã đối tác: $partnerCode",
                              style: context.textStyle12.copyWith(
                                color: Colors.grey[600],
                              ),
                            ),
                            if ((profile.phoneNumber ?? '').trim().isNotEmpty) ...[
                              const SizedBox(height: 2),
                              Text(
                                "SĐT: ${profile.phoneNumber}",
                                style: context.textStyle12.copyWith(
                                  color: Colors.grey[600],
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 24),

                _buildSectionHeader(context, "Thông tin & Cài đặt"),
                _buildMenuItem(
                  context,
                  icon: Icons.edit_rounded,
                  label: "Cập nhật thông tin nhà xe",
                  onTap: () => _goEditProfile(profile),
                ),
                _buildMenuItem(
                  context,
                  icon: Icons.lock_outline_rounded,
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

                const SizedBox(height: 40),
                AppButton(
                  label: "Đăng xuất",
                  type: AppButtonType.outline,
                  onPressed: () => _onLogout(context),
                ),
                const SizedBox(height: 24),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildSectionHeader(BuildContext context, String title) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8, top: 4),
      child: Align(
        alignment: Alignment.centerLeft,
        child: Text(
          title,
          style: context.textStyle16.copyWith(
            fontWeight: FontWeight.w700,
            color: Colors.grey[800],
          ),
        ),
      ),
    );
  }

  Widget _buildMenuItem(
      BuildContext context, {
        required IconData icon,
        required String label,
        required VoidCallback onTap,
      }) {
    return Container(
      margin: const EdgeInsets.only(bottom: 10),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(14),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.04),
            blurRadius: 8,
            offset: const Offset(0, 3),
          ),
        ],
      ),
      child: ListTile(
        leading: Icon(icon, color: Colors.blueAccent),
        title: Text(label, style: context.textStyle14),
        trailing: const Icon(
          Icons.chevron_right_rounded,
          color: Colors.grey,
          size: 20,
        ),
        onTap: onTap,
      ),
    );
  }
}

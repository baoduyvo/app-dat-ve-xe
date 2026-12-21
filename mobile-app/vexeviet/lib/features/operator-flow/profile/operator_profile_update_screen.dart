import 'dart:io';

import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

import '../../../common/di/injector.dart';
import '../models/operator_profile.dart';
import '../models/request/operator_update_profile_request.dart';
import '../repositories/operator_repository.dart';

class OperatorProfileUpdateScreen extends StatefulWidget {
  final OperatorProfile initial;

  const OperatorProfileUpdateScreen({
    super.key,
    required this.initial,
  });

  @override
  State<OperatorProfileUpdateScreen> createState() =>
      _OperatorProfileUpdateScreenState();
}

class _OperatorProfileUpdateScreenState extends State<OperatorProfileUpdateScreen> {
  final _formKey = GlobalKey<FormState>();

  final _nameCtrl = TextEditingController();
  final _phoneCtrl = TextEditingController();

  bool _saving = false;
  bool _uploading = false;

  File? _pickedAvatar;

  // ✅ dùng để bust cache khi upload xong
  int _avatarBust = DateTime.now().millisecondsSinceEpoch;

  OperatorRepository get _repo => getIt<OperatorRepository>();

  @override
  void initState() {
    super.initState();
    _nameCtrl.text = widget.initial.fullName ?? '';
    _phoneCtrl.text = widget.initial.phoneNumber ?? '';
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    _phoneCtrl.dispose();
    super.dispose();
  }

  String? _validateName(String? v) {
    final s = (v ?? '').trim();
    if (s.isEmpty) return 'Vui lòng nhập tên nhà xe';
    if (s.length < 3) return 'Tên quá ngắn';
    return null;
  }

  String? _validatePhone(String? v) {
    final s = (v ?? '').trim();
    if (s.isEmpty) return 'Vui lòng nhập số điện thoại';
    final digits = s.replaceAll(RegExp(r'\D'), '');
    if (digits.length < 9 || digits.length > 12) {
      return 'Số điện thoại không hợp lệ';
    }
    return null;
  }

  String? _normalizedUrl(String? url) {
    final u = (url ?? '').trim();
    if (u.isEmpty) return null;
    // nếu backend trả "default.png" thì coi như không có ảnh
    if (u.toLowerCase() == 'default.png') return null;

    // ✅ cache-bust để đảm bảo thấy ảnh mới sau upload
    final sep = u.contains('?') ? '&' : '?';
    return '$u${sep}t=$_avatarBust';
  }

  Future<void> _pickImage() async {
    try {
      final picker = ImagePicker();
      final XFile? picked = await picker.pickImage(
        source: ImageSource.gallery,
        imageQuality: 85,
      );
      if (picked == null) return;

      setState(() {
        _pickedAvatar = File(picked.path);
      });
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Chọn ảnh thất bại: $e')),
      );
    }
  }

  Future<void> _uploadAvatarIfNeeded() async {
    if (_pickedAvatar == null) return;

    setState(() => _uploading = true);
    try {
      await _repo.updateOperatorLogo(file: _pickedAvatar!);

      // ✅ đổi bust để lần sau load ảnh mới chắc chắn
      if (mounted) {
        setState(() {
          _avatarBust = DateTime.now().millisecondsSinceEpoch;
        });
      }

      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Cập nhật ảnh thành công')),
      );
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Cập nhật ảnh thất bại: $e')),
      );
    } finally {
      if (mounted) setState(() => _uploading = false);
    }
  }

  Future<void> _onSave() async {
    if (_saving) return;

    final ok = _formKey.currentState?.validate() ?? false;
    if (!ok) return;

    final fullName = _nameCtrl.text.trim();
    final phoneNumber = _phoneCtrl.text.trim();

    final oldName = (widget.initial.fullName ?? '').trim();
    final oldPhone = (widget.initial.phoneNumber ?? '').trim();

    final nameChanged = fullName != oldName;
    final phoneChanged = phoneNumber != oldPhone;

    setState(() => _saving = true);

    try {
      // ✅ Chỉ gọi PUT /profile khi thực sự có đổi name/phone
      if (nameChanged || phoneChanged) {
        await _repo.updateOperatorProfile(
          OperatorUpdateProfileRequest(
            fullName: nameChanged ? fullName : null,
            phoneNumber: phoneChanged ? phoneNumber : null,
          ),
        );
      }

      // ✅ Upload avatar nếu có chọn
      await _uploadAvatarIfNeeded();

      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Cập nhật thành công')),
      );

      Navigator.pop(context, true);
    } catch (e) {
      if (!mounted) return;

      final msg = e.toString().toLowerCase();
      if (msg.contains('phone_number') && msg.contains('already exists')) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Số điện thoại đã tồn tại. Vui lòng nhập số khác.'),
          ),
        );
      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Cập nhật thất bại: $e')),
        );
      }
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;

    final avatarFile = _pickedAvatar;
    final avatarUrl = _normalizedUrl(widget.initial.avatarUrl);

    ImageProvider? avatarProvider;
    if (avatarFile != null) {
      avatarProvider = FileImage(avatarFile);
    } else if (avatarUrl != null) {
      avatarProvider = NetworkImage(avatarUrl);
    }

    return Scaffold(
      backgroundColor: cs.surface,
      appBar: AppBar(
        title: Text(
          'Cập nhật thông tin nhà xe',
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: cs.surface,
        elevation: 0,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Form(
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Avatar
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(16),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(16),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.05),
                        blurRadius: 10,
                        offset: const Offset(0, 4),
                      ),
                    ],
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Ảnh đại diện',
                        style: context.textStyle16.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 12),
                      Row(
                        children: [
                          CircleAvatar(
                            radius: 34,
                            backgroundColor: cs.primary.withValues(alpha: 0.1),
                            backgroundImage: avatarProvider,
                            child: avatarProvider == null
                                ? const Icon(Icons.person_rounded, size: 34)
                                : null,
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: ElevatedButton.icon(
                              onPressed:
                              (_saving || _uploading) ? null : _pickImage,
                              icon: const Icon(Icons.photo_library_rounded),
                              label: const Text('Chọn ảnh'),
                              style: ElevatedButton.styleFrom(
                                backgroundColor: cs.primary,
                                foregroundColor: Colors.white,
                                padding:
                                const EdgeInsets.symmetric(vertical: 12),
                                shape: RoundedRectangleBorder(
                                  borderRadius: BorderRadius.circular(14),
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                      if (_uploading) ...[
                        const SizedBox(height: 10),
                        Row(
                          children: const [
                            SizedBox(
                              width: 16,
                              height: 16,
                              child: CircularProgressIndicator(strokeWidth: 2),
                            ),
                            SizedBox(width: 8),
                            Text('Đang upload ảnh...'),
                          ],
                        ),
                      ],
                    ],
                  ),
                ),

                const SizedBox(height: 16),

                // Info
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(16),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(16),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.05),
                        blurRadius: 10,
                        offset: const Offset(0, 4),
                      ),
                    ],
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Thông tin cơ bản',
                        style: context.textStyle16.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 12),
                      TextFormField(
                        controller: _nameCtrl,
                        validator: _validateName,
                        textInputAction: TextInputAction.next,
                        decoration: InputDecoration(
                          labelText: 'Tên nhà xe',
                          hintText: 'VD: CÔNG TY TNHH...',
                          prefixIcon: const Icon(Icons.business_rounded),
                          filled: true,
                          fillColor: Colors.grey[50],
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(14),
                            borderSide: BorderSide.none,
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      TextFormField(
                        controller: _phoneCtrl,
                        validator: _validatePhone,
                        keyboardType: TextInputType.phone,
                        textInputAction: TextInputAction.done,
                        onFieldSubmitted: (_) => _onSave(),
                        decoration: InputDecoration(
                          labelText: 'Số điện thoại',
                          hintText: 'VD: 0912345678',
                          prefixIcon: const Icon(Icons.phone_rounded),
                          filled: true,
                          fillColor: Colors.grey[50],
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(14),
                            borderSide: BorderSide.none,
                          ),
                        ),
                      ),
                      const SizedBox(height: 16),
                      SizedBox(
                        width: double.infinity,
                        child: ElevatedButton.icon(
                          onPressed: _saving ? null : _onSave,
                          icon: _saving
                              ? const SizedBox(
                            width: 18,
                            height: 18,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              color: Colors.white,
                            ),
                          )
                              : const Icon(Icons.save_rounded),
                          label: Text(_saving ? 'Đang lưu...' : 'Lưu'),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: cs.primary,
                            foregroundColor: Colors.white,
                            padding: const EdgeInsets.symmetric(vertical: 14),
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(14),
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 12),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

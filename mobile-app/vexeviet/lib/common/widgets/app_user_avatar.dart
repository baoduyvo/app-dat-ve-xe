import 'package:flutter/material.dart';

class AppUserAvatar extends StatelessWidget {
  final String avatarUrl;
  final String userName;

  const AppUserAvatar({
    super.key,
    required this.avatarUrl,
    required this.userName,
  });

  DecorationImage get buildThumbnailAsset => DecorationImage(
        image: AssetImage('assets/images/default_avatar_user.jpg'),
        fit: BoxFit.cover,
      );

  DecorationImage get buildThumbnailNetwork => DecorationImage(
        image: NetworkImage(avatarUrl),
        onError: (context, error) => buildThumbnailAsset,
        fit: BoxFit.cover,
      );

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 60,
      height: 60,
      decoration: BoxDecoration(
        color: Colors.grey.shade50,
        shape: BoxShape.circle,
        image: avatarUrl.isEmpty ? buildThumbnailAsset : buildThumbnailNetwork,
      ),
    );
  }
}

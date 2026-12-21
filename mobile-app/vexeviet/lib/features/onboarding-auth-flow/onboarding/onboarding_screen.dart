import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/services/local_storage_service.dart';
import 'package:vexeviet/common/widgets/app_button.dart';

class OnboardingScreen extends StatefulWidget {
  const OnboardingScreen({super.key});

  @override
  State<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends State<OnboardingScreen> {
  final PageController _controller = PageController();
  int _currentIndex = 0;

  final List<Map<String, String>> _pages = [
    {
      'image': 'assets/images/onboard_bus.png',
      'titleKey': 'onboarding_title_1',
      'subtitleKey': 'onboarding_subtitle_1',
    },
    {
      'image': 'assets/images/onboard_ticket.png',
      'titleKey': 'onboarding_title_2',
      'subtitleKey': 'onboarding_subtitle_2',
    },
    {
      'image': 'assets/images/onboard_location.png',
      'titleKey': 'onboarding_title_3',
      'subtitleKey': 'onboarding_subtitle_3',
    },
  ];

  Future<void> _onNext() async {
    if (_currentIndex < _pages.length - 1) {
      _controller.nextPage(
        duration: const Duration(milliseconds: 400),
        curve: Curves.easeInOut,
      );
    } else {
      await LocalStorageService.setBool('seen_onboarding', true);
      if (!mounted) return;
      Navigator.pushReplacementNamed(context, AppRouter.login);
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      body: SafeArea(
        child: Column(
          children: [
            // Slide content
            Expanded(
              child: PageView.builder(
                controller: _controller,
                onPageChanged: (i) => setState(() => _currentIndex = i),
                itemCount: _pages.length,
                itemBuilder: (_, index) {
                  final item = _pages[index];
                  return Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 24,
                      vertical: 40,
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Expanded(
                          child: Image.asset(
                            item['image']!,
                            fit: BoxFit.contain,
                          ),
                        ),
                        const SizedBox(height: 32),
                        Text(
                          context.tr(item['titleKey'] ?? ''),
                          textAlign: TextAlign.center,
                          style: context.textStyle22.copyWith(
                            fontWeight: FontWeight.w700,
                            color: colorScheme.primary,
                          ),
                        ),
                        const SizedBox(height: 16),
                        Text(
                          context.tr(item['subtitleKey'] ?? ''),
                          textAlign: TextAlign.center,
                          style: context.textStyle14.copyWith(
                            color: colorScheme.onSurface.withValues(alpha: 0.7),
                            height: 1.6,
                          ),
                        ),
                      ],
                    ),
                  );
                },
              ),
            ),

            // Dot indicators
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: List.generate(_pages.length, (index) {
                final isActive = index == _currentIndex;
                return AnimatedContainer(
                  duration: const Duration(milliseconds: 300),
                  margin: const EdgeInsets.symmetric(horizontal: 4),
                  height: 8,
                  width: isActive ? 22 : 8,
                  decoration: BoxDecoration(
                    color: isActive
                        ? colorScheme.primary
                        : colorScheme.primary.withValues(alpha: 0.2),
                    borderRadius: BorderRadius.circular(12),
                  ),
                );
              }),
            ),

            const SizedBox(height: 24),

            // Continue button
            Padding(
              padding: const EdgeInsets.symmetric(
                horizontal: 24.0,
                vertical: 32.0,
              ),
              child: AppButton(
                label: _currentIndex == _pages.length - 1
                    ? context.tr("onboarding_start_now")
                    : context.tr("onboarding_continue"),
                onPressed: _onNext,
                type: AppButtonType.primary,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

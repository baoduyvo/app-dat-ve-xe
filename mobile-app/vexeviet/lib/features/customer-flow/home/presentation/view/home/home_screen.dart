import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_image.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/popular_trip_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/home-client/home_client_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/home/home_customer_header.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/home/home_search_card.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/status/popular_trip_list_loading.dart';

class CustomerHomeScreen extends StatefulWidget {
  const CustomerHomeScreen({super.key});

  @override
  State<CustomerHomeScreen> createState() => _CustomerHomeScreenState();
}

class _CustomerHomeScreenState extends State<CustomerHomeScreen> {
  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      body: SafeArea(
        child: RefreshIndicator(
          onRefresh: () async {
            context.read<HomeClientBloc>().add(
              const GetPopularRoutesEvent(limit: 5),
            );
          },
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Header
                const HomeCustomerHeader(),
        
                const SizedBox(height: 4),
        
                Text(
                  context.tr('home_where_to_go'),
                  style: context.textStyle16.copyWith(
                    color: colorScheme.onSurface.withValues(alpha: 0.7),
                  ),
                ),
        
                const SizedBox(height: 24),
        
                // Search Card
                const HomeSearchCard(),
        
                const SizedBox(height: 32),
        
                // Banner
                Container(
                  height: 140,
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(16),
                    image: const DecorationImage(
                      image: AssetImage('assets/images/banner_promo.png'),
                      fit: BoxFit.cover,
                    ),
                  ),
                  child: Container(
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(16),
                      gradient: LinearGradient(
                        colors: [
                          Colors.black.withValues(alpha: 0.4),
                          Colors.transparent,
                        ],
                        begin: Alignment.bottomCenter,
                        end: Alignment.topCenter,
                      ),
                    ),
                    padding: const EdgeInsets.all(16),
                    alignment: Alignment.bottomLeft,
                    child: Text(
                      context.tr('home_promo_title'),
                      style: context.textStyle16.copyWith(
                        color: Colors.white,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                ),
        
                const SizedBox(height: 32),
        
                // Popular Trips Header
                Text(
                  context.tr('home_popular_trips'),
                  style: context.textStyle18.copyWith(
                    fontWeight: FontWeight.w700,
                    color: colorScheme.onSurface,
                  ),
                    textAlign: TextAlign.start,
                ),
        
                const SizedBox(height: 16),
        
                // Popular Trips List
                BlocBuilder<HomeClientBloc, HomeClientState>(
                  builder: (__, state) {
                    if (state.popularRoutesStatus ==
                        PopularRoutesStatus.loading) {
                      return const PopularTripListLoading();
                    }
        
                    if (state.popularRoutesStatus ==
                        PopularRoutesStatus.failure) {
                      return Center(
                        child: Text(
                          context.tr('home_popular_load_failed'),
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[600],
                          ),
                        ),
                      );
                    }
        
                    if (state.popularRoutes.isEmpty &&
                        state.popularRoutesStatus ==
                            PopularRoutesStatus.success) {
                      return Center(
                        child: Text(
                          context.tr('home_popular_empty'),
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[600],
                          ),
                        ),
                      );
                    }
        
                    return Column(
                      children: state.popularRoutes.map((route) {
                        return _buildPopularTripCard(route, colorScheme);
                      }).toList(),
                    );
                  },
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildPopularTripCard(
    PopularTripResponse route,
    ColorScheme colorScheme,
  ) {
    return GestureDetector(
      onTap: () {
        Navigator.pushNamed(
          context,
          AppRouter.tripSearch,
          arguments: TripSearchRequest(
            fromProvince: route.fromProvince,
            toProvince: route.toProvince,
          ),
        );
      },
      child: Container(
        margin: const EdgeInsets.only(bottom: 16),
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(14),
          boxShadow: [
            BoxShadow(
              color: Colors.black.withValues(alpha: 0.05),
              blurRadius: 8,
              offset: const Offset(0, 4),
            ),
          ],
        ),
        child: Row(
          children: [
            // Operator logo or default icon
            if (route.operatorLogoUrl != null)
              ClipRRect(
                borderRadius: BorderRadius.circular(8),
                child: AppImage(
                  imageUrl: route.operatorLogoUrl,
                  width: 48,
                  height: 48,
                  fit: BoxFit.cover,
                ),
              )
            else
              Container(
                width: 48,
                height: 48,
                decoration: BoxDecoration(
                  color: colorScheme.primary.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Icon(
                  Icons.directions_bus_rounded,
                  color: colorScheme.primary,
                  size: 28,
                ),
              ),
            const SizedBox(width: 12),

            // Route info
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    route.routeDisplay,
                    style: context.textStyle16.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    route.priceRangeDisplay,
                    style: context.textStyle14.copyWith(
                      color: Colors.grey[600],
                    ),
                  ),
                  if (route.totalBookings > 0) ...[
                    const SizedBox(height: 4),
                    Row(
                      children: [
                        Icon(
                          Icons.people_outline,
                          size: 14,
                          color: Colors.grey[500],
                        ),
                        const SizedBox(width: 4),
                        Text(
                          '${route.totalBookings} ${context.tr('home_booking_count')}',
                          style: context.textStyle12.copyWith(
                            color: Colors.grey[500],
                          ),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),

            const Icon(Icons.chevron_right_rounded, color: Colors.grey),
          ],
        ),
      ),
    );
  }
}

# NOVA Bengali Localization Review Document

The following Bengali user-facing strings are defined in `app/src/main/res/values-bn/strings.xml` and verified by `LocalizationTest.kt`. Please review these translations for natural phrasing and astronomical terminology accuracy in Bengali.

---

## Strings for Review

| Resource Key (`name`) | English Resource Value | Bengali Resource Value (`values-bn/strings.xml`) |
| :--- | :--- | :--- |
| `app_name` | Sky Tracker | স্কাই ট্র্যাকার |
| `title_main` | SKY TRACKER | স্কাই ট্র্যাকার |
| `gps_searching` | GPS: SEARCHING | জিটিএস: খোঁজা হচ্ছে |
| `gps_status_format` | GPS: %s | জিটিএস: %s |
| `sensors_ready` | SENSORS: READY | সেন্সর: প্রস্তুত |
| `target_sirius` | TARGET: SIRIUS | লক্ষ্য: লুব্ধক (সিরিয়াস) |
| `tab_home` | HOME | হোম |
| `tab_skylens` | SKY LENS | স্কাই লেন্স |
| `tab_radar` | RADAR | রাডার |
| `tab_missions` | MISSIONS | মিশন |
| `tab_memory` | MEMORY | মেমরি |
| `tab_ai` | AI | এআই |
| `whats_above_you` | WHAT'S ABOVE YOU? | আপনার মাথার ওপর কী আছে? |
| `explore_the_sky` | EXPLORE THE SKY | আকাশ অন্বেষণ করুন |
| `tonights_mission` | TONIGHT'S MISSION | আজকের রাতের মিশন |
| `can_i_see_the_stars` | CAN I SEE THE STARS TONIGHT? | আজ রাতে কি তারা দেখা যাবে? |
| `why_does_nova_think_this` | WHY DOES NOVA THINK THIS? | নোভা কেন এমন মনে করে? |
| `my_sky_journey` | MY SKY JOURNEY | আমার আকাশ যাত্রা |
| `hilal_sighting_prediction` | HILAL CRESCENT SIGHTING PREDICTION | হিলাল চাঁদ দেখার পূর্বাভাস |
| `solar_safety_warning` | SOLAR SAFETY WARNING | সূর্য পর্যবেক্ষণে সতর্কতা |
| `guardian_hud_title` | GUARDIAN NIGHT VISION HUD | গার্ডিয়ান নাইট ভিশন এইচইউডি |
| `guardian_red_mode` | TACTICAL RED MODE ACTIVE | ট্যাকটিক্যাল রেড মোড সক্রিয় |
| `diagnostics_title` | SENSOR DIAGNOSTICS & INTEGRITY | সেন্সর ডায়াগনস্টিকস ও সততা |
| `onboarding_welcome` | WELCOME TO NOVA SKY INTELLIGENCE | নোভা স্কাই ইন্টেলিজেন্সে স্বাগতম |
| `title_labs` | EXPERIMENTAL LABS | পরীক্ষামূলক ল্যাবস |
| `labs_experimental_banner` | EXPERIMENTAL & UNVERIFIED FEATURES — USE WITH CAUTION | পরীক্ষামূলক ও যাচাইহীন বৈশিষ্ট্য — সতর্কতার সাথে ব্যবহার করুন |
| `labs_explanation` | These features are experimental and have not yet passed full verification tests against external reference datasets. They remain OFF by default. | এই বৈশিষ্ট্যগুলি পরীক্ষামূলক এবং এখনও বাহ্যিক রেফারেন্স ডেটাসেটের সাথে সম্পূর্ণ যাচাইকরণ পরীক্ষায় উত্তীর্ণ হয়নি। এগুলি ডিফল্টভাবে বন্ধ থাকে। |
| `lab_hilal_title` | Hilal Crescent Sighting | হিলাল চাঁদ দেখা |
| `lab_hilal_desc` | Hilal visibility predictions. Gated because Moon position error (0.13°..0.45°) exceeds 0.02° target tolerance. | হিলাল চাঁদের দৃশ্যমানতার পূর্বাভাস। চাঁদের অবস্থান ত্রুটি (০.১৩°..০.৪৫°) লক্ষ্য সীমার বেশি হওয়ায় বন্ধ। |
| `lab_photo_solver_title` | Sky Photo Solver | আকাশ ছবি সলভার |
| `lab_photo_solver_desc` | Starlight photo plate solver. Sample photo fixture absent from test resources. | তারার ছবি প্লেট সলভার। টেস্ট রিসোর্সে নমুনার ছবি অনুপস্থিত। |
| `lab_real_terrain_title` | Real-Horizon DEM Terrain | প্রকৃত দিগন্ত ডিইএম ভূখণ্ড |
| `lab_real_terrain_desc` | SRTM elevation terrain occlusion. SRTM DEM raster tile absent from refs folder. | ডিইএম ভূখণ্ডের দিগন্ত প্রোফাইল। রেফারেন্স ফোল্ডারে ডিইএম ফাইল অনুপস্থিত। |
| `lab_point_together_title` | Point Together P2P Sync | পয়েন্ট টুগেদার পিটুপি সিঙ্ক |
| `lab_point_together_desc` | Multi-device P2P spatial alignment mesh pending hardware verification testing. | মাল্টি-ডিভাইস পিটুপি স্থানিক সিঙ্ক সিস্টেম। হার্ডওয়্যার পরীক্ষা অপেক্ষমাণ। |
| `lab_sky_meter_title` | Sky Light Pollution Meter | আকাশের আলো দূষণ মিটার |
| `lab_sky_meter_desc` | Camera photometric luminance light meter pending sensor calibration suite. | ক্যামেরা ভিত্তিক আলোর পরিমাপক। সেন্সর ক্যালিব্রেশন অপেক্ষমাণ। |
| `lab_magnetic_map_title` | Geomagnetic Anomaly Map | ভূ-চৌম্বকীয় এনোমালি ম্যাপ |
| `lab_magnetic_map_desc` | Local magnetic anomaly map overlay pending WMM 2025 reference dataset. | স্থানীয় চৌম্বকীয় এনোমালি মানচিত্র। WMM 2025 রেফারেন্স ডেটাসেট অপেক্ষমাণ। |
| `lab_global_explorer_title` | Global Stargazing Explorer | গ্লোবাল স্টারগেজিং এক্সপ্লোরার |
| `lab_global_explorer_desc` | Global dark sky preserve directory pending backend PostGIS spatial verification. | বিশ্বব্যাপী অন্ধকার আকাশ নির্দেশিকা। পোস্টজিআইএস স্থানিক তথ্য যাচাই অপেক্ষমাণ। |
| `approximate_pass` | Approximate | আনুমানিক |

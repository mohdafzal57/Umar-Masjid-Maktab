import re
from collections import defaultdict

with open('/home/mohd-afzal/.android/studio/agent/conversations/Umar-Masjid-c74d85964bf19a999e31cdffd8e7b4/62c39dd1-6f8f-404e-ae95-529677ff03cf/session/tools/find_files/call_13078541554203374014/find_files.txt') as f:
    lines = f.readlines()

renames = {
    'core/common/Helper.kt': ('DateRanges.kt', 'Avoid vague "Helper" suffix. Contains top-level date range functions.'),
    'core/common/extensions/DateUtils.kt': ('DateExt.kt', 'Avoid "Utils" suffix. Contains date extension functions.'),
    'core/common/extensions/UiExtensions.kt': ('ConfigurationExt.kt', 'Avoid vague "UiExtensions" name. Contains Configuration extensions.'),
    'core/data/repository/HomeDashboardRepository.kt': ('OfflineFirstDashboardRepository.kt', 'Standardize with other OfflineFirst repositories and interface name.'),
    'core/network/constructUrl.kt': ('UrlBuilder.kt', 'Kotlin files should use PascalCase and describe responsibility.'),
    'core/network/responseToResult.kt': ('HttpResponseExt.kt', 'PascalCase requirement and name reflects Ktor response extension.'),
    'core/network/safeCall.kt': ('NetworkCall.kt', 'PascalCase requirement.'),
    'core/presentation/util/AuthErrorToString.kt': ('SupabaseAuthErrorExt.kt', 'Better reflects that it provides extension functions for SupabaseAuthError.'),
    'core/presentation/util/NetworkErrorToString.kt': ('NetworkErrorExt.kt', 'Better reflects that it provides extension functions for NetworkError.'),
    'core/ui/components/CommonGridComponents.kt': ('MonospaceSectionHeader.kt', 'Name should reflect the primary composable contained within.'),
    'feature/attendance/presentation/attendanceEntry.kt': ('AttendanceNavigation.kt', 'PascalCase requirement. "Navigation" suffix aligns with Now in Android.'),
    'feature/attendance_bar_chart/presentation/AttendanceChartEntry.kt': ('AttendanceBarChartNavigation.kt', 'Aligns with Navigation file naming conventions.'),
    'feature/authentication/loginEntry.kt': ('LoginNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/authentication/resetPasswordEntry.kt': ('ResetPasswordNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/authentication/signupEntry.kt': ('SignUpNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/authentication/updatePasswordEntry.kt': ('UpdatePasswordNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/home/presentation/homeEntry.kt': ('HomeNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/payment/presentation/paymentsEntry.kt': ('PaymentsNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/payment/presentation/components/EmptyPaidScreen.kt': ('PaymentPages.kt', 'File contains multiple Page and Card composables, not just an empty screen.'),
    'feature/report/presentation/ReportsEntry.kt': ('ReportsNavigation.kt', 'Aligns with Navigation file naming conventions.'),
    'feature/search/presentation/SearchEntry.kt': ('SearchNavigation.kt', 'Aligns with Navigation file naming conventions.'),
    'feature/settings/presentation/settingsEntry.kt': ('SettingsNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/student/presentation/studentEntry.kt': ('StudentNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'feature/student/presentation/components/EmptyStudentState.kt': ('EmptyStudentsState.kt', 'Match the pluralization of the actual composable name.'),
    'feature/student_payment/presentation/StudentPaymentEntry.kt': ('StudentPaymentNavigation.kt', 'Aligns with Navigation file naming conventions.'),
    'feature/sync/presentation/syncActivityEntry.kt': ('SyncActivityNavigation.kt', 'PascalCase requirement. Aligns with Navigation conventions.'),
    'test_permissions.kt': ('(Delete)', 'Empty root-level test file.')
}

packages = defaultdict(list)
for line in lines:
    line = line.strip()
    if not line.endswith(')') or '.kt' not in line:
        continue
    # parse out the path
    parts = line.split()
    path = parts[0]
    
    # Extract package path relative to src/main/java/com/example/umarmasjid/ (or androidTest / test)
    package = "root"
    filename = path.split('/')[-1]
    rel_path = path
    
    if "src/main/java/com/example/umarmasjid/" in path:
        sub_path = path.split("src/main/java/com/example/umarmasjid/")[1]
        package = "/".join(sub_path.split('/')[:-1])
        if package == "":
            package = "app (root)"
        rel_path = sub_path
    elif "src/test/java/" in path:
        package = "test"
        filename = path.split('/')[-1]
    elif "src/androidTest/java/" in path:
        package = "androidTest"
        filename = path.split('/')[-1]
    elif path == "/home/mohd-afzal/StudioProjects/Nizaam-e-Maktab/test_permissions.kt":
        package = "root"
        filename = "test_permissions.kt"
        rel_path = "test_permissions.kt"

    proposed = "-"
    reason = "Retained (Matches standard conventions)"
    
    for k, v in renames.items():
        if rel_path == k:
            proposed = v[0]
            reason = v[1]

    packages[package].append((filename, proposed, reason))

md_lines = ["# Kotlin Naming Standardization Audit\n"]
md_lines.append("This document outlines the proposed renaming for all Kotlin files in the project to adhere to official Kotlin conventions and Android guidelines.\n")

for pkg in sorted(packages.keys()):
    md_lines.append(f"## Package: `{pkg}`\n")
    md_lines.append("| Current filename | Proposed filename | Reason |")
    md_lines.append("|---|---|---|")
    for file, prop, reason in sorted(packages[pkg]):
        md_lines.append(f"| `{file}` | `{prop}` | {reason} |")
    md_lines.append("\n")

with open("/home/mohd-afzal/.cache/Google/AndroidStudio2026.2.3/projects/nizaam-e-maktab.4711603/.artifacts/6f74f777-32c4-4344-97e8-28e313b31c8d/naming_audit_report.artifact.md", "w") as out:
    out.write("\n".join(md_lines))

print("Markdown generated!")

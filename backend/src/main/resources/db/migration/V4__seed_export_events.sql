INSERT INTO export_events (
  id, user_id, template_id, template_version_id, input_format, input_file_size,
  input_width, input_height, output_format, jpeg_quality, output_file_size,
  output_width, output_height, batch_size, batch_index, success, error_code,
  duration_ms, safe_mode, app_version, device_model, extension_json, created_at
) VALUES
  (5000001, 1000001, 2000001, 2100001, 'JPEG', 2457600, 1600, 1067, 'JPEG', 95, 2688000, 1760, 1280, 1, 1, 1, NULL, 820, 0, '0.1.0', 'dev-emulator', '{}', NOW(3)),
  (5000002, 1000001, 2000002, 2100002, 'PNG', 3657728, 1200, 1200, 'PNG', NULL, 3891200, 1360, 1448, 1, 1, 1, NULL, 980, 0, '0.1.0', 'dev-emulator', '{}', NOW(3))
ON DUPLICATE KEY UPDATE created_at = VALUES(created_at);

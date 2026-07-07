ALTER TABLE payments RENAME COLUMN qr_code_text TO pix_payload;
ALTER TABLE payments RENAME COLUMN qr_code_image TO pix_image_base64;

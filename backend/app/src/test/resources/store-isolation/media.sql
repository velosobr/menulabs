WITH sample_image AS (
    INSERT INTO media.images (store_id, id) VALUES (current_setting('menulabs.store_id')::uuid, gen_random_uuid()) RETURNING store_id, id
), sample_use AS (
    INSERT INTO media.image_uses (store_id, used_by, image_id) SELECT store_id, 'profile', id FROM sample_image
)
INSERT INTO media.image_versions (store_id, image_id, width, height) SELECT store_id, id, 320, 240 FROM sample_image;

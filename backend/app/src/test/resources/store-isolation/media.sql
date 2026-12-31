WITH sample_image AS (
    INSERT INTO media.images (store_id, id) VALUES (current_setting('menulabs.store_id')::uuid, gen_random_uuid()) RETURNING store_id, id
)
INSERT INTO media.image_versions (store_id, image_id, width, height) SELECT store_id, id, 320, 240 FROM sample_image;

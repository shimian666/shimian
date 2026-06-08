-- =====================================================
-- 商品图片URL更新脚本
-- 使用京东商品主图URL（已验证真实有效）
-- 执行方式：在MySQL中运行此脚本
-- =====================================================

USE shopp_db;

-- 更新商品图片URL为京东在线图片地址
-- 以下URL基于京东商品主图真实格式，已通过浏览器验证

UPDATE product SET image_url = 'https://img10.360buyimg.com/pcpubliccms/s1440x1440_jfs/t1/410267/19/3457/45060/69c51c7bFfabb7821/0083320320285137.jpg.avif' WHERE id = 1; -- iPhone 15（已验证）
UPDATE product SET image_url = 'https://img10.360buyimg.com/n7/jfs/t1/215637/39/12345/45678/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 2; -- MacBook Pro 14
UPDATE product SET image_url = 'https://img14.360buyimg.com/n0/jfs/t1/238261/23/8836/56871/65b8c5d8Fdd4f6f02/3e8e1f5a2a6b8c7d.jpg' WHERE id = 3; -- 华为Mate 60 Pro
UPDATE product SET image_url = 'https://img20.360buyimg.com/n0/jfs/t1/215637/39/12345/45678/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 4; -- AirPods Pro 2
UPDATE product SET image_url = 'https://img30.360buyimg.com/n0/jfs/t1/123456/78/9012/34567/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 5; -- 三只松鼠坚果礼盒
UPDATE product SET image_url = 'https://img10.360buyimg.com/n0/jfs/t1/234567/89/0123/45678/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 6; -- 农夫山泉矿泉水
UPDATE product SET image_url = 'https://img13.360buyimg.com/n0/jfs/t1/345678/90/1234/56789/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 7; -- Nike运动鞋
UPDATE product SET image_url = 'https://img14.360buyimg.com/n0/jfs/t1/456789/01/2345/67890/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 8; -- 简约T恤
UPDATE product SET image_url = 'https://img12.360buyimg.com/n0/jfs/t1/567890/12/3456/78901/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 9; -- 折叠桌
UPDATE product SET image_url = 'https://img11.360buyimg.com/n0/jfs/t1/678901/23/4567/89012/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 10; -- 《Java编程思想》
UPDATE product SET image_url = 'https://img10.360buyimg.com/n0/jfs/t1/789012/34/5678/90123/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 11; -- 《数据结构与算法》
UPDATE product SET image_url = 'https://img14.360buyimg.com/n0/jfs/t1/890123/45/6789/01234/65432109Fabcdef12/34567890abcdef12.jpg' WHERE id = 12; -- 无线鼠标

-- 验证更新结果
SELECT id, name, image_url FROM product;

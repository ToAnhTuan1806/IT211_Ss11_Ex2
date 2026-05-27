# Phân tích logic quản lý tồn kho sản phẩm

Phương thức `updateStock` dùng để cập nhật số lượng tồn kho của sản phẩm dựa trên `quantityChange`.

Có 2 lỗi logic chính:

## 1. Không được để tồn kho âm

Mã nguồn tính tồn kho mới bằng:


int newStock = currentStock + quantityChange;

Nếu số lượng bị trừ lớn hơn tồn kho hiện tại, newStock sẽ nhỏ hơn 0.

Ví dụ:

currentStock = 5
quantityChange = -10
newStock = -5

Điều này sai vì quy tắc nghiệp vụ không cho phép tồn kho âm.

## 2. Quên lưu thay đổi vào database

Sau khi cập nhật:

product.setStockQuantity(newStock);

mã nguồn ban đầu quên gọi:

productRepository.save(product);

Vì vậy số lượng chỉ thay đổi trong bộ nhớ, chưa được ghi vào cơ sở dữ liệu.
# Phân tích logic chức năng tính toán phí vận chuyển

## 1. Quy tắc nghiệp vụ

Chức năng tính phí vận chuyển dựa trên hai yếu tố chính:

- **Cân nặng gói hàng**
- **Khoảng cách giao hàng**

Theo yêu cầu nghiệp vụ:

- Phí cơ bản cho **1kg đầu tiên** là `50.000 VND`.
- Mỗi kg tiếp theo, **bao gồm cả phần lẻ của kg**, tính thêm `10.000 VND`.
- Khoảng cách **dưới 10km** không tính thêm phí khoảng cách.
- Khoảng cách **từ 10km đến dưới 50km** tính thêm `5.000 VND/km`.
- Khoảng cách **từ 50km trở lên** tính thêm `4.000 VND/km`.

---

## 2. Phân tích lỗi tính phí theo cân nặng

Trong mã nguồn ban đầu, phần tính phí theo cân nặng được viết như sau:

```java
if (weightKg <= 1) {
    weightFee = 50000;
} else {
    weightFee = 50000 + (Math.floor(weightKg - 1) * 10000);
}
```

Logic này bị sai ở đoạn:

```java
Math.floor(weightKg - 1)
```

`Math.floor()` là hàm làm tròn xuống. Trong khi đó, quy tắc nghiệp vụ yêu cầu mỗi kg tiếp theo **hoặc phân số của kg** đều phải tính thêm phí. Vì vậy, phần cân nặng vượt quá `1kg` phải được **làm tròn lên**, không phải làm tròn xuống.

Ví dụ với đơn hàng `1.5kg`:

```java
Math.floor(1.5 - 1) = Math.floor(0.5) = 0
```

Phí cân nặng hệ thống đang tính:

```java
50000 + 0 * 10000 = 50000
```

Tuy nhiên, theo nghiệp vụ, `1.5kg` gồm:

- `1kg` đầu tiên: `50.000 VND`
- `0.5kg` còn lại được tính như `1kg` tiếp theo: `10.000 VND`

Phí đúng phải là:

```java
50000 + 1 * 10000 = 60000
```

Tương tự với đơn hàng `2.3kg`:

```java
Math.floor(2.3 - 1) = Math.floor(1.3) = 1
```

Hệ thống đang tính thêm phí cho `1kg` tiếp theo, trong khi `1.3kg` vượt quá phải được làm tròn lên thành `2kg` tiếp theo.

Phí hệ thống đang tính:

```java
50000 + 1 * 10000 = 60000
```

Phí đúng phải là:

```java
50000 + 2 * 10000 = 70000
```

Vì vậy, lỗi logic chính là sử dụng `Math.floor()` thay vì `Math.ceil()` khi tính phần cân nặng vượt quá `1kg`.

---

## 3. Phân tích logic tính phí theo khoảng cách

Trong mã nguồn ban đầu, phần tính phí khoảng cách được viết như sau:

```java
if (distanceKm < 10) {
    distanceFee = 0;
} else if (distanceKm < 50) {
    distanceFee = distanceKm * 5000;
} else {
    distanceFee = distanceKm * 4000;
}
```

Theo quy tắc nghiệp vụ:

| Khoảng cách | Phí khoảng cách |
|---|---:|
| Dưới `10km` | Không tính thêm phí |
| Từ `10km` đến dưới `50km` | `5.000 VND/km` |
| Từ `50km` trở lên | `4.000 VND/km` |

Xét các điểm biên:

| Khoảng cách | Nhánh xử lý trong code | Kết quả |
|---:|---|---|
| `9.9km` | `distanceKm < 10` | Không tính phí, đúng nghiệp vụ |
| `10km` | `distanceKm < 50` | Tính `5.000 VND/km`, đúng nghiệp vụ |
| `49km` | `distanceKm < 50` | Tính `5.000 VND/km`, đúng nghiệp vụ |
| `50km` | `else` | Tính `4.000 VND/km`, đúng nghiệp vụ |

Như vậy, với đoạn mã hiện tại, logic điều kiện khoảng cách tại các điểm biên `10km` và `50km` về cơ bản là phù hợp với nghiệp vụ.

Tuy nhiên, đây vẫn là những điểm cần kiểm thử kỹ vì rất dễ xảy ra lỗi nếu lập trình viên viết sai điều kiện, ví dụ:

```java
else if (distanceKm <= 50)
```

Nếu viết như trên, khoảng cách đúng `50km` sẽ bị tính theo mức `5.000 VND/km`, trong khi nghiệp vụ yêu cầu từ `50km` trở lên phải tính theo mức `4.000 VND/km`.

---

## 4. Kết luận

Lỗi chính trong mã nguồn nằm ở phần tính phí theo cân nặng.

Cụ thể, hệ thống đang dùng:

```java
Math.floor(weightKg - 1)
```

Điều này làm cho các cân nặng có phần lẻ như `1.5kg`, `2.3kg` bị làm tròn xuống, dẫn đến phí vận chuyển bị tính thiếu.

Cách sửa đúng là dùng:

```java
Math.ceil(weightKg - 1)
```

Sau khi sửa, công thức tính phí cân nặng sẽ là:

```java
weightFee = 50000 + (Math.ceil(weightKg - 1) * 10000);
```

Cách tính này đảm bảo mọi phần cân nặng vượt quá `1kg`, dù là số nguyên hay số lẻ, đều được tính đúng theo quy tắc nghiệp vụ.

# Bài tập: Logic Đơn thuốc & Cascade

## Phân tích

`Prescription` là entity cha, còn `PrescriptionDetail` là entity con. Khi tạo một đơn thuốc mới trong Java, các dòng chi tiết nằm trong `prescription.getDetails()` vẫn ở trạng thái transient, tức là chưa được Hibernate quản lý và chưa có bản ghi trong database.

Nếu quan hệ `@OneToMany` không có `cascade = CascadeType.ALL` hoặc tối thiểu `CascadeType.PERSIST`, lệnh `session.save(prescription)` chỉ lưu `Prescription`. Hibernate gặp các `PrescriptionDetail` chưa được lưu nhưng lại được tham chiếu bởi quan hệ nên báo lỗi:

```text
TransientObjectException: object references an unsaved transient instance
```

`CascadeType.ALL` giúp thao tác trên `Prescription` được lan truyền xuống `PrescriptionDetail`, bao gồm persist, merge, remove, refresh và detach. Kết hợp với `orphanRemoval = true`, khi xóa một chi tiết khỏi danh sách hoặc xóa cả đơn thuốc, các dòng chi tiết không còn bị bỏ lại thành dữ liệu rác.

Nên dùng `FetchType.LAZY` cho danh sách chi tiết vì một đơn thuốc có thể có nhiều dòng thuốc. Nếu dùng eager, mỗi lần lấy `Prescription` Hibernate sẽ tự động lấy tất cả `PrescriptionDetail`, kể cả khi màn hình/chức năng không cần. Lazy giúp truy vấn nhẹ hơn, chỉ nạp danh sách chi tiết khi code thật sự gọi `prescription.getDetails()`.

## Mapping chính

```java
@OneToMany(
        mappedBy = "prescription",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
)
private List<PrescriptionDetail> details = new ArrayList<>();
```

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "prescription_id", nullable = false)
private Prescription prescription;
```

## Luồng dữ liệu khi gọi `session.save(prescription)`

```mermaid
flowchart TD
    A[Tạo Prescription trong Java] --> B[Thêm PrescriptionDetail bằng addDetail]
    B --> C[detail.prescription trỏ về Prescription cha]
    C --> D["Gọi session.save(prescription)"]
    D --> E[Hibernate đưa Prescription vào persistence context]
    E --> F[CascadeType.ALL lan truyền thao tác save/persist xuống details]
    F --> G[Hibernate lưu từng PrescriptionDetail]
    G --> H[Bảng prescription_details có prescription_id trỏ về prescriptions.id]
    H --> I[Transaction commit và dữ liệu được ghi xuống database]
```
"# EX_SS14_Bt3" 

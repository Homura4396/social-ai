import React, { useState, useEffect } from "react";
import {
  Table,
  Button,
  Modal,
  Form,
  Input,
  Select,
  DatePicker,
  Radio,
  message,
  Tag,
  Space,
  Popconfirm,
} from "antd";
import { PlusOutlined, EditOutlined, DeleteOutlined, UndoOutlined } from "@ant-design/icons";
import moment from "moment";
import axios from "axios";
import { BASE_URL, TOKEN_KEY } from "../constants";

const { Option } = Select;

const STATUS_OPTIONS = [
  { value: "APPLIED",        label: "Applied",        color: "blue"   },
  { value: "ASSESSED",       label: "Assessed",       color: "orange" },
  { value: "INTERVIEWED",    label: "Interviewed",    color: "purple" },
  { value: "OFFER_RECEIVED", label: "Offer Received", color: "green"  },
];

const statusLabel = (v) => STATUS_OPTIONS.find((s) => s.value === v)?.label ?? v;
const statusColor = (v) => STATUS_OPTIONS.find((s) => s.value === v)?.color ?? "default";

function JobTracker() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [hasUndo, setHasUndo] = useState(false);
  const [sortBy, setSortBy] = useState("date");
  const [form] = Form.useForm();

  const authHeaders = () => ({
    Authorization: `Bearer ${localStorage.getItem(TOKEN_KEY)}`,
  });

  const fetchApplications = (sort = sortBy) => {
    setLoading(true);
    axios
      .get(`${BASE_URL}/job-applications?sortBy=${sort}`, { headers: authHeaders() })
      .then((res) => setApplications(res.data))
      .catch(() => message.error("Failed to fetch applications"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchApplications(sortBy);
  }, [sortBy]);

  const openAddModal = () => {
    setEditingRecord(null);
    form.resetFields();
    form.setFieldsValue({ appliedDate: moment() });
    setModalOpen(true);
  };

  const openEditModal = (record) => {
    setEditingRecord(record);
    form.setFieldsValue({
      companyName: record.companyName,
      status: record.status,
      appliedDate: record.appliedDate ? moment(record.appliedDate) : moment(),
    });
    setModalOpen(true);
  };

  const handleSubmit = () => {
    form
      .validateFields()
      .then((values) => {
        const payload = {
          ...values,
          appliedDate: values.appliedDate
            ? values.appliedDate.format("YYYY-MM-DD")
            : moment().format("YYYY-MM-DD"),
        };

        const req = editingRecord
          ? axios.put(`${BASE_URL}/job-applications/${editingRecord.id}`, payload, {
              headers: authHeaders(),
            })
          : axios.post(`${BASE_URL}/job-applications`, payload, {
              headers: authHeaders(),
            });

        req
          .then(() => {
            message.success(editingRecord ? "Updated successfully" : "Added successfully");
            setModalOpen(false);
            setHasUndo(true);
            fetchApplications();
          })
          .catch(() =>
            message.error(editingRecord ? "Failed to update" : "Failed to add")
          );
      })
      .catch(() => {});
  };

  const handleDelete = (id) => {
    axios
      .delete(`${BASE_URL}/job-applications/${id}`, { headers: authHeaders() })
      .then(() => {
        message.success("Deleted successfully");
        setHasUndo(true);
        fetchApplications();
      })
      .catch(() => message.error("Failed to delete"));
  };

  const handleUndo = () => {
    axios
      .post(`${BASE_URL}/job-applications/undo`, {}, { headers: authHeaders() })
      .then((res) => {
        message.success("Undo successful");
        setHasUndo(res.data.hasMore);
        fetchApplications();
      })
      .catch(() => message.error("Nothing to undo"));
  };

  const columns = [
    {
      title: "Company",
      dataIndex: "companyName",
      key: "companyName",
    },
    {
      title: "Status",
      dataIndex: "status",
      key: "status",
      render: (status) => (
        <Tag color={statusColor(status)}>{statusLabel(status)}</Tag>
      ),
    },
    {
      title: "Applied Date",
      dataIndex: "appliedDate",
      key: "appliedDate",
      render: (val) => (val ? moment(val).format("MMM D, YYYY") : "-"),
    },
    {
      title: "Actions",
      key: "actions",
      render: (_, record) => (
        <Space>
          <Button
            icon={<EditOutlined />}
            size="small"
            onClick={() => openEditModal(record)}
          >
            Edit
          </Button>
          <Popconfirm
            title="Delete this application?"
            onConfirm={() => handleDelete(record.id)}
            okText="Confirm"
            cancelText="Cancel"
          >
            <Button icon={<DeleteOutlined />} size="small" danger>
              Delete
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: "80px 24px 24px" }}>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: 16,
        }}
      >
        <h2 style={{ margin: 0 }}>Job Application Tracker</h2>
        <Space>
          <Radio.Group
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value)}
            buttonStyle="solid"
          >
            <Radio.Button value="date">By Date</Radio.Button>
            <Radio.Button value="status">By Status</Radio.Button>
          </Radio.Group>
          <Button
            icon={<UndoOutlined />}
            onClick={handleUndo}
            disabled={!hasUndo}
          >
            Undo
          </Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={openAddModal}>
            Add Application
          </Button>
        </Space>
      </div>

      <Table
        rowKey="id"
        dataSource={applications}
        columns={columns}
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title={editingRecord ? "Edit Application" : "Add Application"}
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText="Confirm"
        cancelText="Cancel"
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item
            name="companyName"
            label="Company Name"
            rules={[{ required: true, message: "Please enter company name" }]}
          >
            <Input placeholder="Enter company name" />
          </Form.Item>
          <Form.Item
            name="status"
            label="Status"
            rules={[{ required: true, message: "Please select a status" }]}
          >
            <Select placeholder="Select status">
              {STATUS_OPTIONS.map((opt) => (
                <Option key={opt.value} value={opt.value}>
                  {opt.label}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="appliedDate"
            label="Applied Date"
            rules={[{ required: true, message: "Please select a date" }]}
          >
            <DatePicker
              style={{ width: "100%" }}
              disabledDate={(d) => d && d.isAfter(moment(), "day")}
            />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default JobTracker;

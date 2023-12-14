
update terminal set last_or_no = 0, last_void_no = 0, last_trans_no = 0, status = 'DayClosed', 
transaction_day_id = null, last_transaction_day_id = null, 
transaction_shift_id = null, last_transaction_shift_id = null;

update retail_exit_terminals 
set pos_shift_id = null, pos_transaction_day_id = null;

update retail_exit_terminals 
set last_pos_shift_id = null, last_pos_transaction_day_id = null;

delete from system_events;
alter sequence system_events_id_seq restart;

delete from audit_logs;
alter sequence audit_logs_id_seq restart;

delete from retail_transactions;
alter sequence retail_transactions_id_seq restart;

delete from official_receipts;
alter sequence official_receipts_id_seq restart;

delete from void_transactions;
alter sequence void_transactions_id_seq restart;

delete from pos_shifts;
alter sequence pos_shifts_id_seq restart;

delete from pos_transaction_days;
alter sequence pos_transaction_days_id_seq restart;

delete from retail_cards;
alter sequence retail_cards_id_seq restart;

delete from vip_transactions;
alter sequence vip_transactions_id_seq restart;

delete from vip_sub_transactions;
alter sequence vip_sub_transactions_id_seq restart;

delete from retail_transaction_reports;
alter sequence retail_transaction_reports_id_seq restart;

delete from bir_reports;
alter sequence bir_reports_id_seq restart;

delete from bir_daily_reports;
alter sequence bir_daily_reports_id_seq restart;

delete from stay_in_reports;
alter sequence stay_in_reports_id_seq restart;

delete from hourly_accountability_reports;
alter sequence hourly_accountability_reports_id_seq restart;

delete from vip_transaction_reports;
alter sequence vip_transaction_reports_id_seq restart;

delete from vip_sub_transaction_report;
alter sequence vip_sub_transaction_report_id_seq restart;

delete from vip_parking_slot_reports;
alter sequence vip_parking_slot_reports_id_seq restart;

delete from vip_non_reserved_reports;
alter sequence vip_non_reserved_reports_id_seq restart;

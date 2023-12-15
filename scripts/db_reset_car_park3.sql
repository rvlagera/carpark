
update terminal set last_or_no = 0, last_void_no = 0, last_trans_no = 0, status = 'DayClose',
transaction_day_id = null, last_transaction_day_id = null, 
transaction_shift_id = null, last_transaction_shift_id = null;

delete from system_log;
alter sequence system_log_id_seq restart;

delete from retail_snapshot;
alter sequence retail_snapshot_id_seq restart;

delete from retail_transaction;
alter sequence retail_transaction_id_seq restart;

delete from void_transaction;
alter sequence void_transaction_id_seq restart;

delete from transaction_shift;
alter sequence transaction_shift_id_seq restart;

delete from transaction_day;
alter sequence transaction_day_id_seq restart;

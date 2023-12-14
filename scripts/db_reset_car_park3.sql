
update terminal set last_or_no = 0, last_void_no = 0, last_trans_no = 0, status = 'DayClose',
transaction_day_id = null, last_transaction_day_id = null, 
transaction_shift_id = null, last_transaction_shift_id = null;

truncate system_log restart identity;

truncate retail_transaction restart identity;

truncate retail_snapshot restart identity;

truncate void_transaction restart identity;

truncate transaction_shift restart identity;

truncate transaction_day restart identity;

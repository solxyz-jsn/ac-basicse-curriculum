class Fee{
  int calc(int amount,String area)
  {
    int fee=amount>=5000?0:600;
      if(area.equals("離島"))
          { fee+=500; }
	return fee;
  }
}
